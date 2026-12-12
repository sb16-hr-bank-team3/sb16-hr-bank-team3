package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.backup.repository.BackupSpecification;
import com.team3.hrbank.backup.repository.BackupSortSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BackupQueryServiceImpl implements BackupQueryService {

    private final BackupRepository backupRepository;
    private final BackupMapper backupMapper;

    @Override
    public Page<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        Pageable pageable
    ) {

        // 기존 검색 조건과 새롭게 구현한 정렬 조건을 결합합니다.
        Specification<Backup> specification =
            BackupSpecification.search(request)
                .and(BackupSortSpecification.sort(sortRequest));

        // 검색 및 정렬 조건을 적용하여 데이터를 조회합니다.
        // 조회된 엔티티를 응답 DTO로 변환합니다.
        return backupRepository
            .findAll(specification, pageable)
            .map(backupMapper::toDto);
    }
}
