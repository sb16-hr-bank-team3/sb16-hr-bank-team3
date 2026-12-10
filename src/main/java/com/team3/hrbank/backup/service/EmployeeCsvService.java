package com.team3.hrbank.backup.service;

import com.team3.hrbank.employee.entity.Employee;
import org.springframework.stereotype.Service;

@Service
// 직원 데이터의 CSV 변환 및 파일 생성을 담당하는 서비스
public class EmployeeCsvService {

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
}
