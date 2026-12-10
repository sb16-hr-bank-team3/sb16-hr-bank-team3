package com.team3.hrbank.backup.service;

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
}
