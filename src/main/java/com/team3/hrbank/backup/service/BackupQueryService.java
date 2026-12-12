package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.global.dto.CursorPageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BackupQueryService {

    // 기존 목록 조회 메서드입니다.
    Page<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        Pageable pageable
    );

    // 커서 기반 페이지네이션으로 백업 이력을 조회합니다.
    CursorPageResponse<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        BackupPageRequest pageRequest
    );
}
