package com.viatech.showTalk.exceptions;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private Map<String, Object> buildBody(HttpStatus status, String message, String requestURI) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", requestURI);
        return body;
    }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateUser(
            DuplicateUserException exception, HttpServletRequest request) {
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status)
                .body(buildBody(status, exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(ProgramAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleProgramAlreadyExists(
            ProgramAlreadyExistsException exception, HttpServletRequest request){
        HttpStatus status = HttpStatus.CONFLICT;

        return ResponseEntity.status(status)
                .body(buildBody(status, exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(
            IllegalArgumentException exception,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status)
                .body(buildBody(
                        status, exception.getMessage(), request.getRequestURI()));
    }


    @ExceptionHandler(ProgramNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProgramNotFound(
            ProgramNotFoundException exception, HttpServletRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status)
                .body(buildBody(status, exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFoundException(
            UserNotFoundException exception,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        return ResponseEntity.status(status)
                .body(buildBody(
                        status, exception.getMessage(), request.getRequestURI()));
    }


    @ExceptionHandler(ProgramIsNotLiveException.class)
    public ResponseEntity<Map<String, Object>> handleProgramIsNotLiveException(
            ProgramIsNotLiveException exception, HttpServletRequest request) {
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status)
                .body(buildBody(status, exception.getMessage(), request.getRequestURI()));
    }

}
