package com.team3.hrbank.file.controller;

import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.file.service.FileService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController implements FileApi {

    private final FileService fileService;

    @Override
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id)
        throws IOException {

        // 1. 파일 메타 정보를 조회한다. (없으면 404)
        FileMetadata metadata = fileService.findById(id);

        // 2. 디스크에서 실제 파일을 읽는다. (없으면 404)
        Resource resource = fileService.loadResource(id);

        // 3. 한글 파일명이 깨지지 않도록 UTF-8로 인코딩해 헤더에 담는다.
        ContentDisposition disposition = ContentDisposition.attachment()
            .filename(metadata.getFileName(), StandardCharsets.UTF_8)
            .build();

        // 4. 길이는 DB 값이 아니라 실제 디스크 파일 크기를 사용한다.
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(metadata.getContentType()))
            .contentLength(resource.contentLength())
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
            .body(resource);
    }
}
