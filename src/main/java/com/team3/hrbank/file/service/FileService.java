package com.team3.hrbank.file.service;

import com.team3.hrbank.file.entity.FileMetadata;
import java.io.InputStream;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    // 직원 프로필 이미지 저장
    FileMetadata save(MultipartFile file);

    // 백업 CSV 및 에러 로그 파일 저장
    FileMetadata save(Path source, String fileName, String contentType);

    // 파일 ID 기반 디스크 저장
    void saveToDisk(Long fileId, InputStream inputStream);

    // 파일 ID로 메타 정보 조회
    FileMetadata findById(Long fileId);

    // 파일 ID로 디스크에 저장된 실제 파일 읽기
    Resource loadResource(Long fileId);

    // 파일 ID로 메타 정보와 디스크 파일 삭제
    void delete(Long fileId);
}
