package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.service.BackupQueryService;
import com.team3.hrbank.backup.service.BackupService;
import com.team3.hrbank.global.dto.CursorPageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/backups")
@RequiredArgsConstructor
public class BackupController implements BackupApi {

    private final BackupService backupService;
    private final BackupMapper backupMapper;
    private final BackupQueryService backupQueryService;

    @Override
    @PostMapping
    public BackupDto createBackup(HttpServletRequest request) {

        String worker = request.getRemoteAddr();

        Backup backup = backupService.executeBackup(worker);

        return backupMapper.toDto(backup);
    }

    @Override
    @GetMapping
    public CursorPageResponse<BackupDto> getAllBackups(
        @Valid @ModelAttribute BackupSearchRequest request,
        @RequestParam(defaultValue = "10") int size
    ) {

        // 1. 페이지 크기 검증
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "페이지 크기는 1 이상 100 이하여야 합니다."
            );
        }

        // 2. 검색 조건에 해당하는 첫 번째 페이지 조회
        Page<BackupDto> page = backupQueryService.findAll(
            request,
            PageRequest.of(0, size)
        );

        List<BackupDto> content = page.getContent();

        // 3. 마지막 백업 이력의 ID 추출
        Long nextIdAfter = content.isEmpty()
            ? null
            : content.get(content.size() - 1).id();

        // 4. 공통 응답 DTO 변환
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
