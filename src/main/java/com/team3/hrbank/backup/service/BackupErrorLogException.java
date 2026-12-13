package com.team3.hrbank.backup.service;

// 이력 저장 오류와 에러 로그 파일 작성 오류를 구분합니다.
class BackupErrorLogException extends RuntimeException {

    BackupErrorLogException(Exception cause) {
        super("백업 에러 로그 파일 저장에 실패했습니다.", cause);
    }
}
