package com.data.exception;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

   
    @ExceptionHandler(UserAlreadyExistException.class)
    public ResponseEntity<?> handleUserExistException(UserAlreadyExistException user) {
        return new ResponseEntity<>(user.getMessage(), HttpStatus.CONFLICT);
    }

    
    @ExceptionHandler(NoSuchUserExistException.class)
    public ResponseEntity<?> handleNoSuchUserException(NoSuchUserExistException user) {
        return new ResponseEntity<>(user.getMessage(), HttpStatus.NOT_FOUND);
    }

   
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> m = new LinkedHashMap<String, String>();
        ex.getBindingResult().getFieldErrors().forEach(e -> m.putIfAbsent(e.getField(), e.getDefaultMessage()));
        String first = m.values().stream().findFirst().orElse("Invalid request");
        Map<String, String> body = new LinkedHashMap<String, String>();
        body.put("message", first);
        body.putAll(m);
        return body;
    }

    @ExceptionHandler(com.razorpay.RazorpayException.class)
    public ResponseEntity<?> handleRazorpay(com.razorpay.RazorpayException e) {
        return new ResponseEntity<>("Payment service error. Try again.", HttpStatus.BAD_GATEWAY);
    }
}
