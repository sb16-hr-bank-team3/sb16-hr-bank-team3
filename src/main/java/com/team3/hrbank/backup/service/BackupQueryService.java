package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.global.dto.CursorPageResponse;

import java.util.Optional;

public interface BackupQueryService {

    Optional<BackupDto> findLatestCompleted();

    // 검색, 정렬 및 커서 페이지네이션을 적용하여
    // 백업 이력 목록을 조회합니다.
    CursorPageResponse<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        BackupPageRequest pageRequest
    );
}
