package com.team3.hrbank.global.exception;

import java.time.Instant;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * 모든 컨트롤러에서 발생하는 예외를 한곳에서 처리한다.
 * 예외 종류별로 상태 코드를 정해서 ErrorResponse 형식으로 응답한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 상태 코드와 예외로 ErrorResponse 응답을 만든다.
     * message에는 예외 메시지, details에는 예외 종류 이름을 담는다.
     */
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, Exception e) {
        ErrorResponse body = new ErrorResponse(
            Instant.now(),
            status.value(),
            e.getMessage(),
            e.getClass().getSimpleName()
        );
        return ResponseEntity.status(status).body(body);
    }
}
