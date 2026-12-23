package com.MyLibrary.Library.Analytics.Exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CubeQueryException.class)
    public ResponseEntity<ApiError> handleCubeQuery(CubeQueryException e) {
        log.warn("Cube query error: {}", e.getMessage());
        return build(HttpStatus.UNPROCESSABLE_ENTITY,
                "I couldn't build a valid query for that question. Please try rephrasing it.");
    }

    @ExceptionHandler(CubeServerException.class)
    public ResponseEntity<ApiError> handleCubeServer(CubeServerException e) {
        log.error("Cube server error: {}", e.getMessage(), e);
        return build(HttpStatus.SERVICE_UNAVAILABLE,
                "Something went wrong on our side. Please try again later.");
    }

    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<ApiError> handleCompletion(CompletionException e) {
        Throwable cause = e.getCause();
        if (cause instanceof CubeQueryException q)  return handleCubeQuery(q);
        if (cause instanceof CubeServerException s) return handleCubeServer(s);
        return handleUnexpected(e);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e) {
        log.error("Unexpected error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected error. Please try again later.");
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(ApiError.of(status.value(), status.getReasonPhrase(), message));
    }
}