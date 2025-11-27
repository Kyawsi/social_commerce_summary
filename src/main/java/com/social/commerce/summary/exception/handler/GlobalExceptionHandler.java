package com.social.commerce.summary.exception.handler;

import com.social.commerce.summary.exception.SystemException;
import com.social.commerce.summary.response.ResponseFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(SystemException.class)
    public ResponseEntity<?> handleCustomDatabaseException(SystemException e) {

        String message = "";
        String errorCode = "";
        message = e.getCustomMessage() != null ? e.getCustomMessage() : e.getCause().getMessage();


        ResponseFormat responseFormat = new ResponseFormat();
        responseFormat.setSuccess(false);
        responseFormat.setData(e.getResponse()!=null ? Optional.of(e.getResponse()) : Optional.<Object>empty());
        responseFormat.setMessage(Optional.ofNullable(message));
        errorCode = ((SystemException) e).getErrorCode() != null ? e.getErrorCode() : null;
        if(errorCode == null || errorCode.equals("500")){
            return new ResponseEntity<>( responseFormat, HttpStatus.INTERNAL_SERVER_ERROR);
        }else if(errorCode.equals("401")){
            return new ResponseEntity<>( responseFormat,HttpStatus.UNAUTHORIZED);
        } else if (errorCode.equals("400")) {
            return new ResponseEntity<>( responseFormat,HttpStatus.BAD_REQUEST);
        }else if(errorCode.equals("403")){
            return new ResponseEntity<>( responseFormat,HttpStatus.FORBIDDEN);
        }

        return null;

    }

}
