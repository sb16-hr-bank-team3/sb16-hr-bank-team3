package com.team3.hrbank.file.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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
}
