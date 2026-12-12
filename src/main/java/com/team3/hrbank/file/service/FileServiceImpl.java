package com.team3.hrbank.file.service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    private final Path storageDirectory;

    public FileServiceImpl(
        @Value("${hrbank.file.storage-path:./data/files}") String storagePath
    ) {
        if (storagePath == null || storagePath.isBlank()) {
            throw new IllegalStateException(
                "파일 저장 경로가 설정되지 않았습니다."
            );
        }

        this.storageDirectory = Path.of(storagePath);
    }

    // 애플리케이션 시작 시 저장 폴더를 생성하고 쓰기 권한을 확인한다.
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

    // 파일 ID를 기반으로 파일을 로컬 디스크에 저장한다.
    @Override
    public void saveToDisk(Long fileId, InputStream inputStream) {

        // 파일 ID 유효성 검증
        if (fileId == null || fileId <= 0) {
            throw new IllegalArgumentException(
                "파일 ID는 양수여야 합니다."
            );
        }

        // 입력 스트림 유효성 검증
        if (inputStream == null) {
            throw new IllegalArgumentException(
                "파일 입력 스트림이 필요합니다."
            );
        }

        // 파일 ID를 파일명으로 사용하여 저장 경로 생성
        Path target = storageDirectory.resolve(fileId.toString());

        try {
            writeNewFile(target, inputStream);
        } catch (IOException | RuntimeException e) {

            // 실제 저장 실패 원인을 서버 로그에 기록한다.
            log.error("파일 저장 실패 (fileId={})", fileId, e);

            // 공통 예외 처리기로 전달한다.
            throw new IllegalStateException(
                "파일 저장에 실패했습니다.", e
            );
        }
    }

    // 실제 파일을 로컬 디스크에 저장한다.
    private void writeNewFile(Path target, InputStream inputStream)
        throws IOException {

        // 동일한 파일이 존재하는 경우 덮어쓰기를 방지한다.
        OutputStream output = Files.newOutputStream(
            target, StandardOpenOption.CREATE_NEW
        );

        try (output) {

            // 입력 스트림의 데이터를 파일에 기록한다.
            inputStream.transferTo(output);

        } catch (IOException | RuntimeException e) {

            // 저장 도중 실패하면 불완전한 파일을 삭제한다.
            try {
                Files.deleteIfExists(target);
            } catch (IOException | SecurityException cleanupError) {

                // 파일 삭제 실패 시 최초 예외를 유지한다.
                e.addSuppressed(cleanupError);
            }

            throw e;
        }
    }
}
