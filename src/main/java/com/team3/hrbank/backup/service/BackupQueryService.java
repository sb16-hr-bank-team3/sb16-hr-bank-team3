package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BackupQueryService {

    // 검색 조건, 정렬 조건, 페이지 정보를 전달받습니다.
    Page<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        Pageable pageable
    );
}
