package com.team3.hrbank.backup.dto.request;

import com.team3.hrbank.backup.entity.BackupStatus;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

// 백업 이력 목록 조회에 필요한 검색 조건을 정의합니다.
public record BackupSearchRequest(

    // 작업자 부분 일치 검색
    String worker,

    // 백업 상태 완전 일치 검색
    BackupStatus status,

    // 백업 시작 시간의 하한값
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    Instant startedAtFrom,

    // 백업 시작 시간의 상한값
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    Instant startedAtTo

) {
    // 시작 시간 검색 범위가 유효한지 검증합니다.
    // 메서드의 반환값이 true인지 검증하는 Bean Validation 어노테이션
    // isValidStartedAtRange()는 Controller에서 @Valid를 통해 DTO의 유효성을 검증할 때 자동으로 실행
    // 검승 성공시(true) -> 컨트롤러 메서드 실행
    // 검증 실패(false)시 400 Bad Request 반환
    // @AssertTrue가 없으면 @Valid를 사용하더라도
    // isValidStartedAtRange() 메서드는 유효성 검증 과정에서 자동으로 호출되지 않습니다.
    // HTTP 요청이 들어오고,
    // Spring이 요청 데이터를 DTO 객체로 변환한 직후에 유효성 검증이 시작됩니다.
    // 즉, Controller 메서드의 본문이 실행되기 전
    @AssertTrue(message = "검색 시작 시간은 종료 시간보다 늦을 수 없습니다.")
    public boolean isValidStartedAtRange() {

        // 한쪽 경계만 전달하거나 모두 전달하지 않은 경우 허용합니다.
        if (startedAtFrom == null || startedAtTo == null) {
            return true;
        }

        // 시작 시간이 종료 시간보다 늦지 않은 경우에만 허용합니다.
        return !startedAtFrom.isAfter(startedAtTo);
    }
}
