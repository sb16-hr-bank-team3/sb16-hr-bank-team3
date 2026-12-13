package com.team3.hrbank.backup.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.team3.hrbank.employee.entity.Employee;
import lombok.RequiredArgsConstructor;
import com.team3.hrbank.backup.repository.BackupEmployeeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
// 직원 데이터의 CSV 변환 및 파일 생성을 담당하는 서비스
public class EmployeeCsvService {
    private final BackupEmployeeRepository employeeRepository;

    // 한 번에 조회할 최대 직원 수를 정의합니다.
    private static final int BATCH_SIZE = 1000;

    // CSV 파일의 첫 번째 행에 들어갈 컬럼명을 정의합니다.
    // static final을 사용하여 클래스 수준의 변경 불가능한 상수로 관리합니다.
    // String.join()을 사용하여 각 컬럼명을 쉼표로 연결합니다.
    private static final String CSV_HEADER = String.join(",",
        "id",
        "employeeNumber",
        "name",
        "email",
        "departmentId",
        "departmentName",
        "position",
        "hireDate",
        "status",
        "profileImageId",
        "createdAt",
        "updatedAt"
    );

    // CSV 규칙에 맞게 데이터를 변환하는 메서드입니다.
    // employee 데이터에는 다양한 타입이 존재함으로 Object 타입을 사용합니다.
    private String escapeCsv(Object value) {

        // null 값은 CSV에서 빈 문자열로 표현합니다.
        if (value == null) {
            return "";
        }

        // 숫자, 날짜, Enum 등 다양한 타입을 문자열로 변환합니다.
        String text = value.toString();

        // 쉼표, 큰따옴표, 줄바꿈이 포함되어 있는지 확인합니다.
        // 이러한 문자가 포함된 값은 CSV 규칙에 따라
        // 전체 문자열을 큰따옴표로 감싸야 합니다.
        if (text.contains(",")
            || text.contains("\"")
            || text.contains("\n")
            || text.contains("\r")) {

            // 문자열 내부의 큰따옴표는 큰따옴표 두 개로 치환합니다.
            text = text.replace("\"", "\"\"");

            // 전체 문자열을 큰따옴표로 감싸서 반환합니다.
            return "\"" + text + "\"";
        }

        // 특수문자가 없다면 기존 문자열을 그대로 반환합니다.
        return text;
    }

    // Employee 객체 하나를 CSV 파일의 한 행으로 변환합니다.
    private String toCsvRow(Employee employee) {

        // 프로필 이미지가 없는 직원도 존재하므로
        // NullPointerException을 방지하기 위해 null 여부를 확인합니다.
        Long profileImageId = employee.getProfileImage() == null
            ? null
            : employee.getProfileImage().getId();

        // 각 필드를 escapeCsv()로 변환하여 특수문자와 null을 처리합니다.
        // String.join()을 사용하여 각 값을 쉼표로 연결합니다.
        // CSV_HEADER에서 정의한 컬럼 순서와 반드시 일치해야 합니다.
        return String.join(",",
            escapeCsv(employee.getId()),
            escapeCsv(employee.getEmployeeNumber()),
            escapeCsv(employee.getName()),
            escapeCsv(employee.getEmail()),
            escapeCsv(employee.getDepartment().getId()),
            escapeCsv(employee.getDepartment().getName()),
            escapeCsv(employee.getPosition()),
            escapeCsv(employee.getHireDate()),
            escapeCsv(employee.getStatus()),
            escapeCsv(profileImageId),
            escapeCsv(employee.getCreatedAt()),
            escapeCsv(employee.getUpdatedAt())
        );
    }

    // 전체 직원 데이터를 포함하는 임시 CSV 파일을 생성합니다.
    public Path createCsvFile() throws IOException {

        // 고유한 이름을 가진 임시 CSV 파일을 생성합니다.
        Path path = Files.createTempFile("employee-backup-", ".csv");

        // UTF-8 인코딩으로 파일을 작성하고 Writer를 자동으로 닫습니다.
        try (BufferedWriter writer = Files.newBufferedWriter(
            path, StandardCharsets.UTF_8
        )) {

            // CSV 헤더를 기록합니다.
            writer.write(CSV_HEADER);
            writer.write("\r\n");

            // 직원 데이터를 1,000명씩 조회하여 CSV 파일에 기록합니다.
            writeEmployeeRows(writer);

        } catch (IOException | RuntimeException e) {

            // 파일 쓰기 또는 DB 조회에 실패하면 임시 파일을 삭제합니다.
            try {
                Files.deleteIfExists(path);
            } catch (IOException deleteException) {

                // 파일 삭제 실패로 인해 최초 예외가 사라지지 않도록 합니다.
                e.addSuppressed(deleteException);
            }

            // 발생한 예외를 호출한 메서드에 전달합니다.
            throw e;
        }

        // 생성된 CSV 파일의 경로를 반환합니다.
        return path;
    }

    // 전체 직원 데이터를 분할 조회하여 CSV 파일에 순차적으로 기록합니다.
    private void writeEmployeeRows(BufferedWriter writer) throws IOException {

        // 자동 생성되는 직원 ID는 양수이므로 0부터 조회를 시작합니다.
        Long lastId = 0L;

        while (true) {

            // 마지막으로 조회한 직원 ID를 기준으로
            // 최대 1,000명의 직원 데이터를 조회합니다.
            List<Employee> employees =
                employeeRepository.findAllByIdGreaterThanOrderByIdAsc(
                    lastId,
                    PageRequest.of(0, BATCH_SIZE)
                );

            // 더 이상 조회할 직원이 없다면 반복문을 종료합니다.
            if (employees.isEmpty()) {
                break;
            }

            // 조회한 직원 데이터를 한 행씩 CSV 파일에 기록합니다.
            for (Employee employee : employees) {

                writer.write(toCsvRow(employee));

                // CSV 형식에 맞게 줄바꿈을 기록합니다.
                writer.write("\r\n");
            }

            // 마지막 직원의 ID를 다음 조회의 커서로 설정합니다.
            // 이전에 조회한 직원을 다시 조회하지 않도록 합니다.
            lastId = employees.get(employees.size() - 1).getId();
        }
    }
}
