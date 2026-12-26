package com.taskmanager.exception;

import com.taskmanager.dtos.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handlerUnknowException(Exception e) {
        log.error("Unknown exception occurred: {}", e.getMessage(), e);
        ApiResponse<?> response = ApiResponse.builder()
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("An unknown error occurred. Please try again later." + e.getMessage())
                .data(null)
                .build();

        return new ResponseEntity<>(
                response,
                HttpStatus.INTERNAL_SERVER_ERROR);

    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handlerNotFoundException(NotFoundException e) {
        log.error("Resource not found: {}", e.getMessage(), e);
        ApiResponse<?> response = ApiResponse.builder()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .message("Resource not found." + e.getMessage())
                .data(null)
                .build();

        return new ResponseEntity<>(
                response,
                HttpStatus.NOT_FOUND);

    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<?>> handlerBadRequest(BadRequestException e) {
        log.error("Bad request: {}", e.getMessage(), e);
        ApiResponse<?> response = ApiResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message("Bad request." + e.getMessage())
                .data(null)
                .build();

        return new ResponseEntity<>(
                response,
                HttpStatus.BAD_REQUEST);

    }
}
