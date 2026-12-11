package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.backup.repository.BackupSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BackupQueryServiceImpl implements BackupQueryService {

    private final BackupRepository backupRepository;
    private final BackupMapper backupMapper;

    // 검색 조건에 해당하는 백업 이력을 조회합니다.
    @Override
    public Page<BackupDto> findAll(
        BackupSearchRequest request,
        Pageable pageable
    ) {

        // Specification을 통해 동적 검색 조건을 생성합니다.
        // Pageable을 통해 조회할 데이터의 범위를 제한합니다.
        // 조회된 Backup 엔티티를 BackupDto로 변환합니다.
        return backupRepository
            .findAll(BackupSpecification.search(request), pageable)
            .map(backupMapper::toDto);
    }
}
