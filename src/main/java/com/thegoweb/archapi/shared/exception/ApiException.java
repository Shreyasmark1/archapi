package com.thegoweb.archapi.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

    @Getter
    private final HttpStatus httpStatus;

    public ApiException(){
        super("Something went wrong!");
        httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public ApiException(String message, HttpStatus httpStatus){
        super(message);
        this.httpStatus = httpStatus;
    }

    public static ApiException badRequest(String message){
        return new ApiException(message, HttpStatus.BAD_REQUEST);
    }

    public static ApiException notFound(String message){
        return new ApiException(message, HttpStatus.NOT_FOUND);
    }

    public static ApiException internalServerError(String message){
        return new ApiException(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
