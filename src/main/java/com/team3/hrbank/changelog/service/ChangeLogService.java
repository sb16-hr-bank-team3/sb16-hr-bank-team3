package com.team3.hrbank.changelog.service;

import com.team3.hrbank.changelog.dto.request.ChangeLogDiffRequest;
import com.team3.hrbank.changelog.entity.ChangeLogType;
import com.team3.hrbank.employee.entity.Employee;
import java.util.List;

public interface ChangeLogService {

    // 직원 등록·수정·삭제 시 직원 서비스에서 호출해 수정 이력을 저장한다
    void create(ChangeLogType type, Employee employee, String memo, String ipAddress,
        List<ChangeLogDiffRequest> diffs);
}
