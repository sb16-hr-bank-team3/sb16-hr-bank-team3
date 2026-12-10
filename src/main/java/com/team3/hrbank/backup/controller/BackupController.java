package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.dto.BackupDto;
import com.team3.hrbank.backup.dto.BackupSearchRequest;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.service.BackupService;
import com.team3.hrbank.backup.service.BackupQueryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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

        // 요청자의 접속 IP 주소를 추출합니다.
        String worker = request.getRemoteAddr();

        // 백업 실행 로직을 호출합니다.
        Backup backup = backupService.executeBackup(worker);

        return backupMapper.toDto(backup);
    }

    // 백업 이력 목록을 검색 조건에 따라 조회합니다.
    @GetMapping
    public Page<BackupDto> getAllBackups(
        @Valid @ModelAttribute BackupSearchRequest request,
        @RequestParam(defaultValue = "10") int size
    ) {

        // 유효하지 않은 페이지 크기를 검증합니다.
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "페이지 크기는 1 이상 100 이하여야 합니다."
            );
        }

        // 검색 조건에 해당하는 첫 번째 페이지를 조회합니다.
        // 커서 기반 페이지네이션은 #41에서 구현합니다.
        return backupQueryService.findAll(
            request,
            PageRequest.of(0, size)
        );
    }
}
