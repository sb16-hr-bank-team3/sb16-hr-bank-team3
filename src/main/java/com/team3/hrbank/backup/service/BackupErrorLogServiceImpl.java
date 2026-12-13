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
public class BackupErrorLogServiceImpl implements BackupErrorLogService {

    private final FileService fileService;

    // 백업 실패 시각과 민감정보를 제외한 실패 원인을 파일로 저장합니다.
    @Override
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
        } catch (IOException | UncheckedIOException | SecurityException e) {
            throw new BackupErrorLogException(e);
        } catch (IllegalStateException e) {
            // FileService가 감싼 파일 오류만 구분하고 트랜잭션 오류는 그대로 전달합니다.
            if (e.getCause() instanceof IOException || e.getCause() instanceof SecurityException) {
                throw new BackupErrorLogException(e);
            }
            throw e;
        }
    }
}
