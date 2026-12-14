package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.service.BackupQueryService;
import com.team3.hrbank.backup.service.BackupService;
import com.team3.hrbank.global.dto.CursorPageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        // 요청자의 IP 주소를 추출합니다.
        String worker = request.getRemoteAddr();

        // 기존 수동 백업 프로세스를 실행합니다.
        Backup backup = backupService.executeBackup(worker);

        return backupMapper.toDto(backup);
    }

    @Override
    @GetMapping("/latest")
    public ResponseEntity<BackupDto> getLatestBackup() {
        return backupQueryService.findLatestCompleted()
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Override
    @GetMapping
    public CursorPageResponse<BackupDto> getAllBackups(
        @Valid @ModelAttribute BackupSearchRequest request,
        @Valid @ModelAttribute BackupSortRequest sortRequest,
        @Valid @ModelAttribute BackupPageRequest pageRequest
    ) {

        // 검색, 정렬, 페이지네이션 요청을 서비스에 전달합니다.
        // 서비스에서 생성한 공통 페이지 응답을 반환합니다.
        return backupQueryService.findAll(
            request,
            sortRequest,
            pageRequest
        );
    }
}
