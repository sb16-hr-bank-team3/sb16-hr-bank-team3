package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.dto.BackupDto;
import com.team3.hrbank.backup.dto.BackupSearchRequest;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.service.BackupService;
import com.team3.hrbank.backup.service.BackupQueryService;
import com.team3.hrbank.global.dto.CursorPageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/backups")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;
    private final BackupMapper backupMapper;
    private final BackupQueryService backupQueryService;

    // 데이터 백업을 실행합니다.
    @PostMapping
    public BackupDto createBackup(HttpServletRequest request) {

        String worker = request.getRemoteAddr();

        Backup backup = backupService.executeBackup(worker);

        return backupMapper.toDto(backup);
    }

    // 검색 조건에 해당하는 백업 이력을 조회합니다.
    @GetMapping
    public CursorPageResponse<BackupDto> getAllBackups(
        @Valid @ModelAttribute BackupSearchRequest request,
        @RequestParam(defaultValue = "10") int size
    ) {

        // 페이지 크기의 유효성을 검증합니다.
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "페이지 크기는 1 이상 100 이하여야 합니다."
            );
        }

        // 검색 조건에 해당하는 첫 번째 페이지를 조회합니다.
        Page<BackupDto> page = backupQueryService.findAll(
            request,
            PageRequest.of(0, size)
        );

        // 조회된 백업 이력 목록을 가져옵니다.
        List<BackupDto> content = page.getContent();

        // 마지막 백업 이력의 ID를 가져옵니다.
        // 검색 결과가 없다면 null로 설정합니다.
        Long nextIdAfter = content.isEmpty()
            ? null
            : content.get(content.size() - 1).id();

        // 프로젝트 공통 응답 DTO로 변환합니다.
        return new CursorPageResponse<>(
            content,
            null, // 실제 커서 생성은 #41에서 구현합니다.
            nextIdAfter,
            page.getSize(),
            page.getTotalElements(),
            page.hasNext()
        );
    }
}
