package com.team3.hrbank.file.service;

import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.file.repository.FileMetadataRepository;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.NoSuchElementException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    private final FileMetadataRepository fileMetadataRepository;
    private final Path storageDirectory;

    public FileServiceImpl(
        FileMetadataRepository fileMetadataRepository,
        @Value("${hrbank.file.storage-path:./data/files}") String storagePath
    ) {
        if (storagePath == null || storagePath.isBlank()) {
            throw new IllegalStateException(
                "파일 저장 경로가 설정되지 않았습니다."
            );
        }

        this.fileMetadataRepository = fileMetadataRepository;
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

    // 직원 프로필 이미지 저장
    @Override
    @Transactional
    public FileMetadata save(MultipartFile file) {

        if (file == null) {
            throw new IllegalArgumentException(
                "저장할 파일이 필요합니다."
            );
        }

        return saveResource(
            file.getResource(),
            file.getOriginalFilename(),
            file.getContentType()
        );
    }

    // 백업 CSV 및 에러 로그 파일 저장
    @Override
    @Transactional
    public FileMetadata save(
        Path source, String fileName, String contentType
    ) {

        if (source == null) {
            throw new IllegalArgumentException(
                "원본 파일 경로가 필요합니다."
            );
        }

        return saveResource(
            new FileSystemResource(source),
            fileName,
            contentType
        );
    }

    // 파일 ID를 기반으로 파일을 로컬 디스크에 저장한다.
    @Override
    public void saveToDisk(Long fileId, InputStream inputStream) {

        if (fileId == null || fileId <= 0) {
            throw new IllegalArgumentException(
                "파일 ID는 양수여야 합니다."
            );
        }

        if (inputStream == null) {
            throw new IllegalArgumentException(
                "파일 입력 스트림이 필요합니다."
            );
        }

        Path target = storageDirectory.resolve(fileId.toString());

        try {
            writeNewFile(target, inputStream);
        } catch (IOException | RuntimeException e) {

            log.error("파일 저장 실패 (fileId={})", fileId, e);

            throw new IllegalStateException(
                "파일 저장에 실패했습니다.", e
            );
        }
    }

    // 파일 ID로 메타 정보를 조회한다.
    // 없으면 NoSuchElementException을 던져 404로 응답하게 한다.
    @Override
    @Transactional(readOnly = true)
    public FileMetadata findById(Long fileId) {
        return fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new NoSuchElementException(
                "파일을 찾을 수 없습니다. id=" + fileId
            ));
    }

    // 파일 ID로 디스크에 저장된 실제 파일을 읽는다.
    // 파일이 없으면 NoSuchElementException을 던져 404로 응답하게 한다.
    @Override
    public Resource loadResource(Long fileId) {
        Path path = storageDirectory.resolve(fileId.toString());

        try {
            // 파일 속성을 읽어 일반 파일인지 확인한다.
            BasicFileAttributes attributes = Files.readAttributes(
                path, BasicFileAttributes.class
            );

            if (!attributes.isRegularFile()) {
                throw new NoSuchElementException(
                    "저장된 파일을 찾을 수 없습니다. id=" + fileId
                );
            }
        } catch (NoSuchFileException e) {
            // 파일이 실제로 없는 경우는 404로 응답한다.
            throw new NoSuchElementException(
                "저장된 파일을 찾을 수 없습니다. id=" + fileId
            );
        } catch (IOException e) {
            // 권한, 디스크 오류 등 접근 문제는 서버 오류(500)로 응답한다.
            log.error("파일 속성 확인 실패 (fileId={})", fileId, e);

            throw new IllegalStateException(
                "파일을 읽는 중 오류가 발생했습니다. id=" + fileId, e
            );
        }

        return new FileSystemResource(path);
    }

    // 파일 메타 정보를 삭제하고, 트랜잭션이 커밋된 뒤 디스크 파일도 삭제한다.
    // 없으면 NoSuchElementException을 던져 404로 응답하게 한다.
    @Override
    @Transactional
    public void delete(Long fileId) {

        // 1. 메타 정보 조회 (없으면 404)
        FileMetadata metadata = fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new NoSuchElementException(
                "파일을 찾을 수 없습니다. id=" + fileId
            ));

        // 2. 메타 정보 삭제
        fileMetadataRepository.delete(metadata);

        // 3. 트랜잭션이 커밋된 뒤에 디스크 파일 삭제
        deleteAfterCommit(fileId);
    }

    // 파일 메타데이터와 실제 파일을 함께 저장한다.
    private FileMetadata saveResource(
        Resource resource, String fileName, String contentType
    ) {

        // 원본 파일명에서 경로 정보를 제거한다.
        String name = StringUtils.getFilename(
            StringUtils.replace(fileName, "\\", "/")
        );

        if (!StringUtils.hasText(name) || name.length() > 255) {
            throw new IllegalArgumentException(
                "파일명은 1~255자여야 합니다."
            );
        }

        // 파일 형식이 없는 경우 기본값을 적용한다.
        String type = StringUtils.hasText(contentType)
            ? contentType
            : "application/octet-stream";

        if (type.length() > 255) {
            throw new IllegalArgumentException(
                "파일 형식은 255자 이하여야 합니다."
            );
        }

        try (InputStream input = resource.getInputStream()) {

            // 파일 메타데이터를 DB에 저장하고 ID를 발급받는다.
            FileMetadata saved = fileMetadataRepository.save(
                new FileMetadata(
                    name,
                    type,
                    resource.contentLength()
                )
            );

            // 발급된 ID를 기반으로 실제 파일을 저장한다.
            saveToDisk(saved.getId(), input);

            // 트랜잭션 롤백 시 파일 삭제 작업을 등록한다.
            deleteOnRollback(saved.getId());

            return saved;

        } catch (IOException e) {

            log.error("파일 읽기 실패", e);

            throw new IllegalStateException(
                "파일 저장에 실패했습니다.", e
            );
        }
    }

    // 트랜잭션이 롤백되면 저장된 실제 파일도 삭제한다.
    private void deleteOnRollback(Long fileId) {

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {

                @Override
                public void afterCompletion(int status) {

                    if (status != STATUS_ROLLED_BACK) {
                        return;
                    }

                    try {
                        Files.deleteIfExists(
                            storageDirectory.resolve(fileId.toString())
                        );
                    } catch (IOException | SecurityException e) {
                        log.error(
                            "롤백 후 파일 삭제 실패 (fileId={})",
                            fileId,
                            e
                        );
                    }
                }
            }
        );
    }

    // 트랜잭션이 커밋된 뒤에만 실제 파일을 삭제한다.
    // 삭제에 실패하면 최대 3회 재시도하고, 모두 실패하면 로그를 남긴다.
    private void deleteAfterCommit(Long fileId) {

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {

                @Override
                public void afterCommit() {

                    for (int attempt = 1; attempt <= 3; attempt++) {
                        try {
                            Files.deleteIfExists(
                                storageDirectory.resolve(fileId.toString())
                            );
                            return;
                        } catch (IOException | SecurityException e) {
                            if (attempt < 3) {
                                log.warn(
                                    "커밋 후 파일 삭제 실패, 재시도 (fileId={}, attempt={}/3)",
                                    fileId,
                                    attempt
                                );
                            } else {
                                log.error(
                                    "커밋 후 파일 삭제 최종 실패 (fileId={})",
                                    fileId,
                                    e
                                );
                            }
                        }
                    }
                }
            }
        );
    }

    // 실제 파일을 로컬 디스크에 저장한다.
    private void writeNewFile(Path target, InputStream inputStream)
        throws IOException {

        // 기존 파일 덮어쓰기 방지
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
