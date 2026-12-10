package com.team3.hrbank.file.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 파일 저장·조회를 맡는 서비스.
 * 로컬 디스크 저장도 이 안에서 처리한다.
 */
@Service
public class FileService {

    // application.yml의 hrbank.file.storage-path 값을 읽어온다.
    // 콜론(:) 뒤는 설정이 없을 때 쓰는 기본값이다.
    @Value("${hrbank.file.storage-path:./data/files}")
    private String storagePath;

    /**
     * 앱이 시작될 때 한 번 실행된다.
     * 저장 폴더가 없으면 만들어 둔다. (이미 있으면 그대로 둔다)
     */
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Path.of(storagePath));
        } catch (IOException e) {
            // 폴더를 못 만들면 앱이 정상 동작할 수 없으므로 시작 단계에서 멈춘다.
            throw new IllegalStateException("파일 저장 폴더를 만들 수 없습니다: " + storagePath, e);
        }
    }
}
