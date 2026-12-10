package com.team3.hrbank.global.exception;

/**
 * 에러가 났을 때 클라이언트에게 돌려줄 응답 형식.
 * GlobalExceptionHandler가 이 모양으로 담아서 보낸다.
 */
public record ErrorResponse() {
}
