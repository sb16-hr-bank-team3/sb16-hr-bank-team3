package com.team3.hrbank.file.service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// 파일 저장·조회를 맡는 서비스.
// 로컬 디스크 저장도 이 안에서 처리한다.
@Service
public class FileServiceImpl implements FileService {

    private final Path storageDirectory;

    public FileServiceImpl(
        @Value("${hrbank.file.storage-path:./data/files}") String storagePath
    ) {
        if (storagePath == null || storagePath.isBlank()) {
            throw new IllegalStateException("파일 저장 경로가 설정되지 않았습니다.");
        }
        this.storageDirectory = Path.of(storagePath);
    }

    // 앱이 시작될 때 저장 폴더를 준비하고 쓰기 권한을 확인한다.
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(storageDirectory);
            if (!Files.isWritable(storageDirectory)) {
                throw new IllegalStateException(
                    "파일 저장 폴더에 쓰기 권한이 없습니다: " + storageDirectory
                );
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                "파일 저장 폴더를 만들 수 없습니다: " + storageDirectory, e
            );
        }
    }

    @Override
    public void saveToDisk(Long fileId, InputStream inputStream)
        throws IOException {

        if (fileId == null || fileId <= 0) {
            throw new IllegalArgumentException("파일 ID는 양수여야 합니다.");
        }

        if (inputStream == null) {
            throw new IllegalArgumentException("파일 입력 스트림이 필요합니다.");
        }

        Path target = storageDirectory.resolve(fileId.toString());

        // 기존 파일이 있으면 여기서 실패하여 덮어쓰기를 방지한다.
        OutputStream output = Files.newOutputStream(
            target, StandardOpenOption.CREATE_NEW
        );

        try (output) {
            inputStream.transferTo(output);
        } catch (IOException | RuntimeException e) {

            // 저장 도중 실패하면 불완전한 파일을 삭제한다.
            try {
                Files.deleteIfExists(target);
            } catch (IOException | SecurityException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw e;
        }
    }
}
