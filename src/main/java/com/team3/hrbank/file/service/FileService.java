package com.team3.hrbank.file.service;

import java.io.InputStream;

public interface FileService {

    // 발급된 파일 ID를 이름으로 저장한다.
    // 입력 스트림은 호출한 쪽에서 닫는다.
    // 파일 저장에 실패하면 IllegalStateException을 던진다.
    void saveToDisk(Long fileId, InputStream inputStream);
}
