package com.team3.hrbank.backup.dto;

import com.team3.hrbank.backup.entity.BackupStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

// 백업 이력 목록 조회에 필요한 검색 조건을 전달받는 DTO입니다.
// 전달되지 않은 검색 조건은 null로 처리합니다.
public record BackupSearchRequest(

    // 작업자 부분 일치 검색에 사용합니다.
    String worker,

    // 백업 상태 완전 일치 검색에 사용합니다.
    BackupStatus status,

    // 검색할 백업 시작 시간의 하한값입니다.
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    Instant startedAtFrom,

    // 검색할 백업 시작 시간의 상한값입니다.
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    Instant startedAtTo

) {
}
