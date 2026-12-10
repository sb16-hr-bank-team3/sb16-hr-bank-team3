package com.team3.hrbank.global.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 모든 컨트롤러에서 발생하는 예외를 한곳에서 처리한다.
 * 예외 종류별로 상태 코드를 정해서 ErrorResponse 형식으로 응답한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
}
