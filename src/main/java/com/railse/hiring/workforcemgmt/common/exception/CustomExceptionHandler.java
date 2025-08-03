package com.railse.hiring.workforcemgmt.common.exception;

import com.railse.hiring.workforcemgmt.common.model.response.Response;
import com.railse.hiring.workforcemgmt.common.model.response.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class CustomExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public final ResponseEntity<Response<Object>> handleNotFound(ResourceNotFoundException ex) {
        return new ResponseEntity<>(new Response<>(null, null,
                new ResponseStatus(404, ex.getMessage())), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public final ResponseEntity<Response<Object>> handleAll(Exception ex) {
        return new ResponseEntity<>(new Response<>(null, null,
                new ResponseStatus(500, "Unexpected error: " + ex.getMessage())), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
