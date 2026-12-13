package com.team3.hrbank.backup.service;

import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.file.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BackupErrorLogService {

    private final FileService fileService;

    // 백업 실패 시각과 민감정보를 제외한 실패 원인을 파일로 저장합니다.
    public FileMetadata save(Long backupId, Instant failedAt, String reason) {

        String content = """
            backupId=%d
            failedAt=%s
            reason=%s
            """.formatted(backupId, failedAt, reason);

        try (BackupTempFile errorLog = BackupTempFile.create(backupId, ".log")) {

            Files.writeString(errorLog.path(), content, StandardCharsets.UTF_8);

            // 실제 파일과 메타데이터는 기존 파일 관리 정책에 따라 저장합니다.
            return fileService.save(
                errorLog.path(),
                "backup-error-" + backupId + ".log",
                "text/plain"
            );
        } catch (IOException e) {
            throw new UncheckedIOException("백업 에러 로그 작성에 실패했습니다.", e);
        }
    }
}
