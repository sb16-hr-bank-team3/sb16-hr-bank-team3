package com.team3.hrbank.global.exception;

import java.time.Instant;
import java.util.NoSuchElementException;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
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
     * MethodArgumentTypeMismatchException: 경로/파라미터 타입이 맞지 않음 (예: /api/employees/abc)
     * HttpMessageNotReadableException: 요청 본문 JSON을 읽을 수 없음 (예: 깨진 JSON, 잘못된 날짜)
     * MissingServletRequestPartException: multipart 요청에 필요한 파트가 없음
     * MaxUploadSizeExceededException: 업로드 파일이 허용 크기를 넘음
     */
    @ExceptionHandler({
        IllegalArgumentException.class,
        MethodArgumentNotValidException.class,
        MethodArgumentTypeMismatchException.class,
        HttpMessageNotReadableException.class,
        MissingServletRequestPartException.class,
        MaxUploadSizeExceededException.class
    })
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
     * 상태 코드를 직접 담아 던진 예외는 그 상태 코드로 응답한다.
     * ResponseStatusException: 예) 이미 진행 중인 백업이 있을 때 409
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException e) {
        return buildResponse(e.getStatusCode(), e.getReason(), e);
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
     * 검증(@Valid) 실패는 DTO에 적은 첫 번째 메시지를 상세 내용으로 쓴다.
     */
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, Exception e) {
        String details = e.getMessage();
        if (e instanceof MethodArgumentNotValidException validException
            && validException.getBindingResult().hasErrors()) {
            details = validException.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        }
        return buildResponse(status, details, e);
    }

    /**
     * 상태 코드와 상세 내용을 받아 ErrorResponse 응답을 만든다.
     * 프론트엔드는 message의 예외 이름으로 오류 종류를 구분하므로(예: IllegalArgumentException이면 이메일 중복 안내),
     * message에는 예외 이름, details에는 사용자에게 보여줄 내용을 담는다. (프로토타입 응답 기준)
     */
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatusCode status, String details, Exception e) {
        ErrorResponse body = new ErrorResponse(
            Instant.now(),
            status.value(),
            e.getClass().getSimpleName(),
            details
        );
        return ResponseEntity.status(status).body(body);
    }
}
