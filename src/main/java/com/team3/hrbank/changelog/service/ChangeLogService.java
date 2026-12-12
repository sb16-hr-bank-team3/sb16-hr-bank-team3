package com.team3.hrbank.changelog.service;

import com.team3.hrbank.changelog.dto.request.ChangeLogCountRequest;
import com.team3.hrbank.changelog.dto.request.ChangeLogDiffRequest;
import com.team3.hrbank.changelog.dto.request.ChangeLogSearchRequest;
import com.team3.hrbank.changelog.dto.response.ChangeLogDetailDto;
import com.team3.hrbank.changelog.dto.response.ChangeLogDto;
import com.team3.hrbank.changelog.entity.ChangeLogType;
import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.global.dto.CursorPageResponse;
import java.util.List;

public interface ChangeLogService {

    // 직원 등록·수정·삭제 시 직원 서비스에서 호출해 수정 이력을 저장한다
    void create(ChangeLogType type, Employee employee, String memo, String ipAddress,
        List<ChangeLogDiffRequest> diffs);

    // 수정 이력 목록을 검색 조건과 커서 기반 페이지로 조회한다
    CursorPageResponse<ChangeLogDto> findAll(ChangeLogSearchRequest request);

    // 수정 이력 하나를 변경 상세와 함께 조회한다
    ChangeLogDetailDto findById(Long id);

    // 기간 안의 수정 이력 건수를 조회한다 (기간이 없으면 최근 7일)
    long count(ChangeLogCountRequest request);
}
