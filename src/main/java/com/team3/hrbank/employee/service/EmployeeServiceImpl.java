package com.team3.hrbank.employee.service;

import com.team3.hrbank.changelog.dto.request.ChangeLogDiffRequest;
import com.team3.hrbank.changelog.entity.ChangeLogType;
import com.team3.hrbank.changelog.service.ChangeLogService;
import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.repository.DepartmentRepository;
import com.team3.hrbank.employee.dto.request.EmployeeCountRequest;
import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.request.EmployeeDistributionRequest;
import com.team3.hrbank.employee.dto.request.EmployeeSearchRequest;
import com.team3.hrbank.employee.dto.request.EmployeeTrendRequest;
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDistributionDto;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.dto.response.EmployeeTrendDto;
import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.employee.entity.EmployeeStatus;
import com.team3.hrbank.employee.mapper.EmployeeMapper;
import com.team3.hrbank.employee.repository.EmployeeGroupCount;
import com.team3.hrbank.employee.repository.EmployeeRepository;
import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.file.service.FileService;
import com.team3.hrbank.global.dto.CursorPageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final ChangeLogService changeLogService;
    private final FileService fileService;

    // 수정 이력 변경 항목 상수화
    private static final String HIRE_DATE = "hireDate";
    private static final String NAME = "name";
    private static final String POSITION = "position";
    private static final String DEPARTMENT = "department";
    private static final String EMAIL = "email";
    private static final String EMPLOYEE_NUMBER = "employeeNumber";
    private static final String STATUS = "status";

    // 커서 안에서 정렬 값과 id를 구분하는 문자
    private static final String CURSOR_SEPARATOR = ":";

    // 항목들 리스트 (프로토타입 응답 순서와 같게)
    private static final List<String> PROPERTIES =
        List.of(HIRE_DATE, NAME, POSITION, DEPARTMENT, EMAIL, EMPLOYEE_NUMBER, STATUS);

    // 정렬 가능한 필드 하나로 묶기 (API 문서 기준)
    private static final Set<String> SORT_FIELDS = Set.of("name", "employeeNumber", "hireDate");
    private static final LocalDate MIN_HIRE_DATE = LocalDate.of(1900, 1, 1);
    private static final LocalDate MAX_HIRE_DATE = LocalDate.of(9999, 12, 31);
    private static final String DELETE_MEMO = "직원 삭제";

    // 직원 수 추이: 기본 조회 구간 수, 최대 시점 수, 집계 대상(재직중, 휴직중)
    private static final int TREND_DEFAULT_PERIODS = 12;
    private static final int TREND_MAX_POINTS = 366;
    private static final List<EmployeeStatus> TREND_STATUSES =
        List.of(EmployeeStatus.ACTIVE, EmployeeStatus.ON_LEAVE);

    @Override
    @Transactional
    public EmployeeDto create(EmployeeCreateRequest request, MultipartFile profile, String ipAddress) {
        // 1. 이메일 중복 확인(대소문자 구분 X), 입사일 확인
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }
        validateHireDate(request.hireDate());

        // 2. 부서 조회
        Department department = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new NoSuchElementException("부서를 찾을 수 없습니다."));

        // 3. 프로필 이미지 저장
        FileMetadata profileImage = saveProfileImage(profile);

        // 4. 직원 저장
        Employee employee = employeeRepository.save(new Employee(
            request.name(),
            request.email(),
            generateEmployeeNumber(request.hireDate()),
            request.position(),
            request.hireDate(),
            department,
            profileImage
        ));

        // 5. 등록 이력 저장
        changeLogService.create(
            ChangeLogType.CREATED,
            employee,
            request.memo(),
            ipAddress,
            createdDiffs(employee)
        );

        return employeeMapper.toDto(employee);
    }

    @Override
    public EmployeeDto findById(Long id) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));
        return employeeMapper.toDto(employee);
    }

    @Override
    public CursorPageResponse<EmployeeDto> findAll(EmployeeSearchRequest request) {

        // 1. 정렬 기준 만들기 (정렬 필드 + id)
        Sort sort = createSort(request.sortField(), request.sortDirection());
        boolean asc = Sort.Direction.fromString(request.sortDirection()).isAscending();

        // 2. 검색 조건 기본값
        String nameOrEmail = emptyToNull(request.nameOrEmail());
        String employeeNumber = emptyToNull(request.employeeNumber());
        String departmentName = emptyToNull(request.departmentName());
        String position = emptyToNull(request.position());
        LocalDate hireDateFrom = request.hireDateFrom() != null ? request.hireDateFrom() : MIN_HIRE_DATE;
        LocalDate hireDateTo = request.hireDateTo() != null ? request.hireDateTo() : MAX_HIRE_DATE;
        List<EmployeeStatus> statuses = request.status() != null
            ? List.of(request.status())
            : List.of(EmployeeStatus.values());

        // 3. 커서 (정렬 값과 마지막 id를 함께 담은 값, 이름 끝 공백을 지키기 위해 trim 하지 않음)
        boolean firstPage = request.cursor() == null || request.cursor().isBlank();
        String cursor = null;
        Long idAfter = 0L;
        LocalDate cursorDate = MIN_HIRE_DATE;
        if (!firstPage) {
            CursorInfo cursorInfo = decodeCursor(request.cursor());
            cursor = cursorInfo.value();
            idAfter = cursorInfo.id();
            if (HIRE_DATE.equals(request.sortField())) {
                cursorDate = parseCursorDate(cursor);
            }
        }

        // 4. 다음 페이지 여부를 알기 위해 size + 1개 조회
        int size = request.size();
        List<Employee> employees = employeeRepository.searchByCursor(
            nameOrEmail, employeeNumber, departmentName, position,
            hireDateFrom, hireDateTo, statuses,
            firstPage, request.sortField(), asc, cursor, cursorDate, idAfter,
            PageRequest.of(0, size + 1, sort)
        );

        boolean hasNext = employees.size() > size;
        if (hasNext) {
            employees = employees.subList(0, size);
        }

        // 5. 다음 커서 = 이번 페이지 마지막 직원의 정렬 값과 id
        String nextCursor = null;
        Long nextIdAfter = null;
        if (hasNext) {
            Employee last = employees.get(employees.size() - 1);
            nextCursor = encodeCursor(cursorValue(last, request.sortField()), last.getId());
            nextIdAfter = last.getId();
        }

        // 6. 검색 조건 전체 인원
        long totalElements = employeeRepository.countBySearch(
            nameOrEmail, employeeNumber, departmentName, position,
            hireDateFrom, hireDateTo, statuses
        );

        // 7. dto 변환
        List<EmployeeDto> content = employees.stream()
            .map(employeeMapper::toDto)
            .toList();

        return new CursorPageResponse<>(
            content,          // 직원 목록
            nextCursor,       // 다음 커서 (정렬 기준 값)
            nextIdAfter,      // 다음 커서 id
            size,             // 페이지 크기
            totalElements,    // 조건에 맞는 전체 인원
            hasNext           // 다음 페이지 여부
        );
    }

    @Override
    @Transactional(readOnly = true)
    public long count(EmployeeCountRequest request) {
        LocalDate fromDate = request.fromDate() != null ? request.fromDate() : MIN_HIRE_DATE;

        LocalDate toDate;
        if (request.toDate() != null) {
            toDate = request.toDate();
        } else if (request.fromDate() != null) {
            toDate = LocalDate.now();
        } else {
            toDate = MAX_HIRE_DATE;
        }

        List<EmployeeStatus> statuses = request.status() != null
            ? List.of(request.status())
            : List.of(EmployeeStatus.values());

        return employeeRepository.countByStatusInAndHireDateBetween(statuses, fromDate, toDate);
    }

    @Override
    public List<EmployeeDistributionDto> getDistribution(EmployeeDistributionRequest request) {
        List<EmployeeGroupCount> groups = switch (request.groupBy()) {
            case "position" -> employeeRepository.countByPosition(request.status());
            default -> employeeRepository.countByDepartment(request.status());
        };

        long total = groups.stream()
            .mapToLong(EmployeeGroupCount::count)
            .sum();

        return groups.stream()
            .map(group -> new EmployeeDistributionDto(
                group.groupKey(),
                group.count(),
                calculatePercentage(group.count(), total)
            ))
            .toList();
    }

    @Override
    public List<EmployeeTrendDto> getTrend(EmployeeTrendRequest request) {
        String unit = request.unit();
        LocalDate to = request.to() != null ? request.to() : LocalDate.now();

        // 1. 시점 목록
        List<LocalDate> dates = new ArrayList<>();
        if (request.from() == null) {
            // 시작일이 없으면 종료일 기준으로 역산 (마지막 시점이 항상 종료일이 되도록)
            for (int i = TREND_DEFAULT_PERIODS; i >= 0; i--) {
                dates.add(plusUnit(to, unit, -i));
            }
        } else {
            // 시작일이 있으면 시작일 기준으로 unit 간격 (월말 날짜가 밀리지 않도록 시작일에서 계산)
            LocalDate from = request.from();
            if (from.isAfter(to)) {
                throw new IllegalArgumentException("시작 일자는 종료 일자보다 늦을 수 없습니다.");
            }
            for (int i = 0; ; i++) {
                LocalDate date = plusUnit(from, unit, i);
                if (date.isAfter(to)) {
                    break;
                }
                if (dates.size() >= TREND_MAX_POINTS) {
                    throw new IllegalArgumentException("조회 구간이 너무 많습니다. 기간이나 단위를 조정해주세요.");
                }
                dates.add(date);
            }
        }

        // 2. 시점별 직원 수와 이전 시점 대비 증감 계산 (첫 시점은 비교 대상이 없어 증감 0, 프로토타입 기준)
        List<EmployeeTrendDto> result = new ArrayList<>();
        Long previous = null;
        for (LocalDate date : dates) {
            long count = countUntil(date);
            long change = previous == null ? 0 : count - previous;
            double changeRate = previous == null || previous == 0 ? 0.0 : calculatePercentage(change, previous);
            result.add(new EmployeeTrendDto(date, count, change, changeRate));
            previous = count;
        }
        return result;
    }

    @Override
    @Transactional
    public void delete(Long id, String ipAddress) {
        // 1. 직원 조회
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));

        // 2. 프로필 이미지 ID 기억하기(clearAutomatically 이전 영속성 컨텍스트 비우기 이전에 실행되어야 함)
        Long profileImageId = employee.getProfileImage() != null
            ? employee.getProfileImage().getId()
            : null;

        // 3. 삭제 이력 저장 (삭제 전 값이 필요해서 먼저 저장한다)
        changeLogService.create(
            ChangeLogType.DELETED,
            employee,
            DELETE_MEMO,
            ipAddress,
            deletedDiffs(employee)
        );

        // 4. 직원 삭제 (이력의 employee_id는 DB가 NULL로 바꾸고 이력은 남음)
        employeeRepository.deleteEmployeeById(employee.getId());

        // 5. 프로필 이미지 삭제
        if (profileImageId != null) {
            fileService.delete(profileImageId);
        }
    }

    // 비율 계산하기 (소수점 둘째자리)
    private double calculatePercentage(Long count, long total) {
        return BigDecimal.valueOf(count * 100)
            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
            .doubleValue();
    }

    // 해당 날짜까지 입사한 재직중, 휴직중 직원 수
    private long countUntil(LocalDate date) {
        return employeeRepository.countByStatusInAndHireDateBetween(TREND_STATUSES, MIN_HIRE_DATE, date);
    }

    // 날짜에 시간 단위만큼 더하기 (음수면 빼기, unit은 요청 검증으로 5가지만 들어옴)
    private LocalDate plusUnit(LocalDate date, String unit, long amount) {
        return switch (unit) {
            case "day" -> date.plusDays(amount);
            case "week" -> date.plusWeeks(amount);
            case "quarter" -> date.plusMonths(amount * 3);
            case "year" -> date.plusYears(amount);
            default -> date.plusMonths(amount);
        };
    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeUpdateRequest request, MultipartFile profile, String ipAddress) {
        // 1. 직원 존재 여부 검증
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));
        // 2. 부서 존재 여부 검증
        Department department = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new NoSuchElementException("부서를 찾을 수 없습니다."));
        // 3. 본인 제외 이메일 중복 검증, 입사일 확인
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new IllegalArgumentException("이미 사용 중인 이메일 입니다.");
        }
        validateHireDate(request.hireDate());

        // 4. 수정 전 값 복사 (스냅샷)
        Map<String, String> before = snapshot(employee);

        // 5. 직원 수정
        employee.update(
            request.name(),
            request.email(),
            department,
            request.position(),
            request.hireDate(),
            request.status()
        );

        // 6. 이미지 교체
        FileMetadata newProfileImage = saveProfileImage(profile);
        if (newProfileImage != null) {
            FileMetadata oldProfileImage = employee.getProfileImage();
            employee.updateProfileImage(newProfileImage);
            if (oldProfileImage != null) {
                fileService.delete(oldProfileImage.getId());
            }
        }

        // 7. 바뀐 항목만 비교 후, 저장
        List<ChangeLogDiffRequest> diffs = compare(before, snapshot(employee));
        if (!diffs.isEmpty() || newProfileImage != null) {
            changeLogService.create(
                ChangeLogType.UPDATED,
                employee,
                request.memo(),
                ipAddress,
                diffs
            );
        }

        return employeeMapper.toDto(employee);
    }

    // 정렬 기준 생성하기
    private Sort createSort(String sortField, String sortDirection) {
        if (!SORT_FIELDS.contains(sortField)) {
            throw new IllegalArgumentException("지원하지 않는 정렬 기준입니다: " + sortField);
        }
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        return Sort.by(direction, sortField).and(Sort.by(direction, "id"));
    }

    // 빈 값은 null로
    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    // 정렬 기준에 맞는 커서 값 꺼내기
    private String cursorValue(Employee employee, String sortField) {
        return switch (sortField) {
            case EMPLOYEE_NUMBER -> employee.getEmployeeNumber();
            case HIRE_DATE -> employee.getHireDate().toString();
            default -> employee.getName();
        };
    }

    // 입사일 커서를 날짜로 변환 (형식이 잘못되면 400)
    private LocalDate parseCursorDate(String cursor) {
        try {
            return LocalDate.parse(cursor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("잘못된 커서 값입니다: " + cursor);
        }
    }

    // 커서 정보 (정렬 값 + 마지막 id)
    private record CursorInfo(String value, Long id) {
    }

    // 정렬 값과 id를 합쳐 커서 만들기 (한글, 공백이 URL에서 깨지지 않도록 Base64)
    private String encodeCursor(String value, Long id) {
        String raw = value + CURSOR_SEPARATOR + id;
        return Base64.getUrlEncoder().withoutPadding()
            .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    // 커서를 정렬 값과 id로 나누기 (형식이 잘못되거나 값이 비었거나 id가 0 이하면 400)
    private CursorInfo decodeCursor(String cursor) {
        CursorInfo cursorInfo;
        try {
            String raw = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            int index = raw.lastIndexOf(CURSOR_SEPARATOR);
            cursorInfo = new CursorInfo(raw.substring(0, index), Long.parseLong(raw.substring(index + 1)));
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("잘못된 커서 값입니다: " + cursor);
        }

        if (cursorInfo.value().isBlank() || cursorInfo.id() <= 0) {
            throw new IllegalArgumentException("잘못된 커서 값입니다: " + cursor);
        }
        return cursorInfo;
    }

    // 사원 번호 생성 메서드 (EMP-입사연도-일련번호, 중복 체크)
    private String generateEmployeeNumber(LocalDate hireDate) {
        String employeeNumber;
        do {
            employeeNumber = "EMP-" + hireDate.getYear() + "-" + System.nanoTime();
        } while (employeeRepository.existsByEmployeeNumber(employeeNumber));
        return employeeNumber;
    }

    // 프로필 이미지 저장 (없으면 null 처리, 이미지 아니면 400 처리)
    private FileMetadata saveProfileImage(MultipartFile profile) {
        if (profile == null || profile.isEmpty()) {
            return null;
        }
        String contentType = profile.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("이미지 형태가 아닙니다.");
        }
        validateImageContent(profile);

        return fileService.save(profile);
    }

    // 입사일 최소값 확인 (조회 기본 범위가 1900-01-01부터라 그 이전 직원은 목록, 직원 수, 추이에서 빠짐)
    private void validateHireDate(LocalDate hireDate) {
        if (hireDate.isBefore(MIN_HIRE_DATE)) {
            throw new IllegalArgumentException("입사일은 1900-01-01 이후여야 합니다.");
        }
    }

    // 실제 파일 내용이 이미지인지 확인 (확장자나 Content-Type만 바꾼 파일 거절)
    private void validateImageContent(MultipartFile profile) {
        try (InputStream raw = profile.getInputStream();
             ImageInputStream input = ImageIO.createImageInputStream(raw)) {
            if (input == null || !ImageIO.getImageReaders(input).hasNext()) {
                throw new IllegalArgumentException("이미지 형태가 아닙니다.");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("이미지 파일을 읽을 수 없습니다.");
        }
    }

    // 등록 이력: 모든 항목이 "없음 -> 등록값"
    private List<ChangeLogDiffRequest> createdDiffs(Employee employee) {
        return compare(Map.of(), snapshot(employee));
    }

    // 삭제 이력: 모든 항목이 "삭제 전 값 -> 없음"
    private List<ChangeLogDiffRequest> deletedDiffs(Employee employee) {
        return compare(snapshot(employee), Map.of());
    }

    // 직원의 현재 값 항목 Map
    private Map<String, String> snapshot(Employee employee) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put(HIRE_DATE, employee.getHireDate().toString());
        values.put(NAME, employee.getName());
        values.put(POSITION, employee.getPosition());
        values.put(DEPARTMENT, employee.getDepartment().getName());
        values.put(EMAIL, employee.getEmail());
        values.put(EMPLOYEE_NUMBER, employee.getEmployeeNumber());
        values.put(STATUS, employee.getStatus().name());
        return values;
    }

    // 전, 후 값 비교 -> 차이 있는 것 항목으로
    private List<ChangeLogDiffRequest> compare(Map<String, String> before, Map<String, String> after) {
        List<ChangeLogDiffRequest> diffs = new ArrayList<>();
        for (String property : PROPERTIES) {
            String beforeValue = before.get(property);
            String afterValue = after.get(property);
            if (!Objects.equals(beforeValue, afterValue)) {
                diffs.add(new ChangeLogDiffRequest(property, beforeValue, afterValue));
            }
        }
        return diffs;
    }

}
