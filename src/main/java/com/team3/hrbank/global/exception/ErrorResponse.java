package com.team3.hrbank.global.exception;

import java.time.Instant;

/**
 * 에러가 났을 때 클라이언트에게 돌려줄 응답 형식.
 * GlobalExceptionHandler가 이 모양으로 담아서 보낸다.
 */
public record ErrorResponse(
    Instant timestamp, // 에러가 발생한 시각
    int status,         // HTTP 상태 코드 (400, 404, 500 등)
    String message,    // 에러 내용 (사용자에게 보여줄 한 줄 설명)
    String details     // 에러 종류 등 자세한 정보
) {
}
