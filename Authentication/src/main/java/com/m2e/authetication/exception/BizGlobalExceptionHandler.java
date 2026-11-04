package com.m2e.authetication.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.m2e.authetication.consts.BizErrorCode;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.common.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.WebRequest;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class BizGlobalExceptionHandler {
  
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseBody
  public ResponseEntity<?> handleMethodArgumentNotValidException(final
                                                                 MethodArgumentNotValidException ex, WebRequest webRequest) {
    List<String> list = ex.getBindingResult().getAllErrors().stream()
        .map(DefaultMessageSourceResolvable::getDefaultMessage)
        .collect(Collectors.toList());

    log.error("Error handleMethodArgumentNotValidException->{}", list);
        /*ErrorResponseDto errorResponseDTO = new ErrorResponseDto(
                webRequest.getDescription(false),
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                LocalDateTime.now()
        );*/
    ApiResponse<?> apiResponse = new ApiResponse<>();
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1017.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  @ResponseBody
  public ResponseEntity<?> handleResourceNotFoundException(final
                                                           ResourceNotFoundException ex, WebRequest webRequest) {
    log.error("Error handleResourceNotFoundException->{}", ex.getMessage());
        /*ErrorResponseDto errorResponseDTO = new ErrorResponseDto(
                webRequest.getDescription(false),
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                LocalDateTime.now()
        );*/
    ApiResponse<?> apiResponse = new ApiResponse<>();
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1018.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(SQLException.class)
  @ResponseBody
  public ResponseEntity<?> handleSQLException(HttpServletRequest request, Exception ex, WebRequest webRequest) throws IOException {
    log.error("Error handleSQLException->{}", ex.getMessage());
    ApiResponse<?> apiResponse = new ApiResponse<>();
        /*ErrorResponseDto errorResponseDTO = new ErrorResponseDto(
                webRequest.getDescription(false),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                LocalDateTime.now()
        );*/
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1000.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(IOException.class)
  @ResponseBody
  public ResponseEntity<?> handleIOException(HttpServletRequest request, Exception ex, WebRequest webRequest) {
    log.error("Error handleIOException->{}", ex.getMessage());
    ApiResponse<?> apiResponse = new ApiResponse<>();
        /*ErrorResponseDto errorResponseDTO = new ErrorResponseDto(
                webRequest.getDescription(false),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                LocalDateTime.now()
        );*/
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1000.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(JsonProcessingException.class)
  @ResponseBody
  public ResponseEntity<?> handleHttpMessageNotReadableException(JsonProcessingException ex, WebRequest webRequest) {
    log.error("Error handleHttpMessageNotReadableException->{}", ex.getMessage());
    ApiResponse<?> apiResponse = new ApiResponse<>();
        /*ErrorResponseDto errorResponseDTO = new ErrorResponseDto(
                webRequest.getDescription(false),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                LocalDateTime.now()
        );*/
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1017.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);

  }

  @ExceptionHandler(RcasException.class)
  @ResponseBody
  public ResponseEntity<?> handleRcasException(RcasException ex, WebRequest webRequest) {
    log.error("Error handleRcasException->{}", ex.getMessage());
    ApiResponse<?> apiResponse = new ApiResponse<>();
        /*ErrorResponseDto errorResponseDTO = new ErrorResponseDto(
                webRequest.getDescription(false),
                HttpStatus.FORBIDDEN,
                ex.getMessage(),
                LocalDateTime.now()
        );*/
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1000.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);

  }

  @ExceptionHandler(BizException.class)
  @ResponseBody
  public ResponseEntity<?> handleBizException(BizException ex, WebRequest webRequest) {
    log.error("Error handleBizException->{}", ex.getMessage());
    ApiResponse<?> apiResponse = new ApiResponse<>();
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1017.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(Exception.class)
  @ResponseBody
  public ResponseEntity<?> handleAllException(Exception ex, WebRequest webRequest) {
    log.error("Exception->{}", ex.getMessage(), ex);
    ApiResponse<?> apiResponse = new ApiResponse<>();
    apiResponse.setMsgHeader(new ErrorResponse(BizErrorCode.CFOAUTH1000.getValue()));
    return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
  }
}
