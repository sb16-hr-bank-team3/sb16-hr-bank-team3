package com.team3.hrbank.global.exception;

import java.time.Instant;
import java.util.NoSuchElementException;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 모든 컨트롤러에서 발생하는 예외를 한곳에서 처리한다.
 * 예외 종류별로 상태 코드를 정해서 ErrorResponse 형식으로 응답한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 잘못된 요청이 들어왔을 때 400으로 응답한다.
     * IllegalArgumentException: 값이 잘못됨
     * MethodArgumentNotValidException: 입력값 검증(@Valid) 실패
     */
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
        return buildResponse(HttpStatus.BAD_REQUEST, e);
    }

    /**
     * 찾는 데이터가 없을 때 404로 응답한다.
     * NoSuchElementException: 조회 결과가 없음 (예: findById().orElseThrow())
     * NoResourceFoundException: 존재하지 않는 주소로 요청함
     */
    // 404 예외들은 추후 이 핸들러에 추가할 것
    @ExceptionHandler({NoSuchElementException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(Exception e) {
        return buildResponse(HttpStatus.NOT_FOUND, e);
    }

    /**
     * 위에서 처리하지 못한 나머지 모든 예외를 500으로 응답한다.
     * 예상하지 못한 서버 내부 오류가 여기로 온다.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleServerError(Exception e) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, e);
    }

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
