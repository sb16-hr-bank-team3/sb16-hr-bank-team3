package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// 백업 이력 조회와 검색 기능을 정의하는 인터페이스입니다.
public interface BackupQueryService {

    // 검색 조건에 해당하는 백업 이력을 조회하고 DTO로 반환합니다.
    // Pageable을 통해 조회할 데이터의 범위를 제한합니다.
    Page<BackupDto> findAll(
        BackupSearchRequest request,
        Pageable pageable
    );
}
