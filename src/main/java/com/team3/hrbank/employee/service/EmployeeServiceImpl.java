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
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDistributionDto;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.employee.entity.EmployeeStatus;
import com.team3.hrbank.employee.mapper.EmployeeMapper;
import com.team3.hrbank.employee.repository.EmployeeGroupCount;
import com.team3.hrbank.employee.repository.EmployeeRepository;
import com.team3.hrbank.global.dto.CursorPageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.file.service.FileService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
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

    // 정렬 가능한 필드 하나로 묶기 (API 문서 기준)
    private static final Set<String> SORT_FIELDS = Set.of("name", "employeeNumber", "hireDate");
    private static final LocalDate MIN_HIRE_DATE = LocalDate.of(1900, 1, 1);
    private static final LocalDate MAX_HIRE_DATE = LocalDate.of(9999, 12, 31);
    private static final String DELETE_MEMO = "직원 삭제";

    @Override
    @Transactional
    public EmployeeDto create(EmployeeCreateRequest request, MultipartFile profile, String ipAddress) {
        // 1. 이메일 중복 확인(대소문자 구분 X)
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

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

        // 1. 정렬 기준 만들기
        Sort sort = createSort(request.sortField(), request.sortDirection());
        Pageable pageable = PageRequest.of(0, request.size(), sort);

        // 2. 검색 조건으로 조회하기
        LocalDate hireDateFrom = request.hireDateFrom() != null ? request.hireDateFrom() : MIN_HIRE_DATE;
        LocalDate hireDateTo = request.hireDateTo() != null ? request.hireDateTo() : MAX_HIRE_DATE;
        List<EmployeeStatus> statuses = request.status() != null
            ? List.of(request.status())
            : List.of(EmployeeStatus.values());

        Page<Employee> page = employeeRepository.search(
            emptyToNull(request.nameOrEmail()),
            emptyToNull(request.employeeNumber()),
            emptyToNull(request.departmentName()),
            emptyToNull(request.position()),
            hireDateFrom,
            hireDateTo,
            statuses,
            pageable
        );

        // 3. dto 변환
        List<EmployeeDto> content = page.getContent().stream()
            .map(employeeMapper::toDto)
            .toList();

        return new CursorPageResponse<>(
            content,                    //직원 목록
            null,                       //nextCursor 자리
            null,                       //nextIdAfter 자리
            request.size(),             //페이지 크기
            page.getTotalElements(),    //조건에 맞는 전체 인원
            page.hasNext()              //다음 페이지 여부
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
    @Transactional
    public void delete(Long id, String ipAddress) {
        // 1. 직원 조회
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));

        // 2. 삭제 이력 저장 (삭제 전 값이 필요해서 먼저 저장한다)
        changeLogService.create(
            ChangeLogType.DELETED,
            employee,
            DELETE_MEMO,
            ipAddress,
            deletedDiffs(employee)
        );

        // 3. 직원 삭제 (이력의 employee_id는 DB가 NULL로 바꾸고 이력은 남음)
        employeeRepository.deleteEmployeeById(employee.getId());
    }

    // 삭제 이력 변경 항목
    private List<ChangeLogDiffRequest> deletedDiffs(Employee employee) {
        return List.of(
            new ChangeLogDiffRequest("hireDate", employee.getHireDate().toString(), null),
            new ChangeLogDiffRequest("name", employee.getName(), null),
            new ChangeLogDiffRequest("position", employee.getPosition(), null),
            new ChangeLogDiffRequest("department", employee.getDepartment().getName(), null),
            new ChangeLogDiffRequest("email", employee.getEmail(), null),
            new ChangeLogDiffRequest("employeeNumber", employee.getEmployeeNumber(), null),
            new ChangeLogDiffRequest("status", employee.getStatus().name(), null)
        );
    }

    // 비율 계산하기 (소수점 둘째자리)
    private double calculatePercentage(Long count, long total) {
        return BigDecimal.valueOf(count * 100)
            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
            .doubleValue();
    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeUpdateRequest request, MultipartFile profile) {
        // 1. 직원 존재 여부 검증
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));
        // 2. 부서 존재 여부 검증
        Department department = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new NoSuchElementException("부서를 찾을 수 없습니다."));
        // 3. 본인 제외 이메일 중복 검증
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new IllegalArgumentException("이미 사용 중인 이메일 입니다.");
        }

        employee.update(
            request.name(),
            request.email(),
            department,
            request.position(),
            request.hireDate(),
            request.status()
        );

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

        return fileService.save(profile);
    }


    private List<ChangeLogDiffRequest> createdDiffs(Employee employee) {
        return List.of(
            new ChangeLogDiffRequest("hireDate", null, employee.getHireDate().toString()),
            new ChangeLogDiffRequest("name", null, employee.getName()),
            new ChangeLogDiffRequest("position", null, employee.getPosition()),
            new ChangeLogDiffRequest("department", null, employee.getDepartment().getName()),
            new ChangeLogDiffRequest("email", null, employee.getEmail()),
            new ChangeLogDiffRequest("employeeNumber", null, employee.getEmployeeNumber()),
            new ChangeLogDiffRequest("status", null, employee.getStatus().name())
        );
    }
}
