package com.familymart.exception;

import com.familymart.model.ResponseWrapper;
import com.familymart.model.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ResponseWrapper<Object>> handleServiceException(ServiceException exception) {
        Status status = new Status("400", exception.getMessage());
        ResponseWrapper<Object> body = new ResponseWrapper<>(status, null);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
}
