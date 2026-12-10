package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.dto.BackupDto;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.service.BackupService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/backups")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;
    private final BackupMapper backupMapper;

    @PostMapping
    public BackupDto createBackup(HttpServletRequest request) {

        // 요청자의 접속 IP 주소 추출
        String worker = request.getRemoteAddr();

        // 백업 실행 로직 호출
        Backup backup = backupService.executeBackup(worker);

        return backupMapper.toDto(backup);
    }
}
