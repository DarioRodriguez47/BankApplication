package com.devsu.hackerearth.backend.account.exception;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request){
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
  }

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ErrorResponse>  handleBusiness(BusinessException ex, HttpServletRequest request){
    return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
  }


  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse>  handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request){
    return build(HttpStatus.BAD_REQUEST, "Malformed JSON request", request);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse>  handleTypeMisMatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request){
    return build(HttpStatus.BAD_REQUEST, "Invalid value for parameter", request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse>  handleGeneric(Exception ex, HttpServletRequest request){
    log.error("Unexpected erro on {}", request.getRequestURI(),ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected internal error", request);
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest request){
    ErrorResponse body = new ErrorResponse(
      LocalDateTime.now(),
      status.value(),
      status.getReasonPhrase(),
      message,
      request.getRequestURI());
    return ResponseEntity.status(status).body(body);

  }




}
