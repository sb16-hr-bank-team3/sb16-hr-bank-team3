package com.team3.hrbank.backup.service;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// 백업에 사용하는 임시 파일을 작업이 끝나는 시점에 정리합니다.
@Slf4j
record BackupTempFile(Long backupId, Path path) implements AutoCloseable {

    static BackupTempFile create(Long backupId, String suffix) throws IOException {
        Path path = Files.createTempFile("employee-backup-", suffix);
        return new BackupTempFile(backupId, path);
    }

    @Override
    public void close() {
        try {
            Files.deleteIfExists(path);
        } catch (IOException | RuntimeException e) {

            // 삭제 실패가 백업 결과나 최초 예외에 영향을 주지 않도록 합니다.
            log.warn(
                "백업 임시 파일 삭제 실패 (backupId={}, file={}, exception={})",
                backupId,
                path.getFileName(),
                e.getClass().getName()
            );
        }
    }
}
