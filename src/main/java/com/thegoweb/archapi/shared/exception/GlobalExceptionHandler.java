package com.thegoweb.archapi.shared.exception;

import com.thegoweb.archapi.shared.model.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // internal server error
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ApiResponse<Object>> exceptionHandler(Throwable ex){
        ApiResponse<Object> res = ApiResponse.failed(ex.getMessage());
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // validation lib
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodArgsNotValidException(MethodArgumentNotValidException ex) {

        Map<String, String> resp = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            resp.put(fieldName, message);
        });

        String errorMessage = "Bad Request: Sorry, your request could not be processed due to a missing or invalid parameter. Please check your input and try again.";

        return new ResponseEntity<>(ApiResponse.failed(errorMessage, resp), HttpStatus.BAD_REQUEST);
    }

}
