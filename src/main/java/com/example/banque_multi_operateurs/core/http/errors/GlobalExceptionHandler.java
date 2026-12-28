package com.example.banque_multi_operateurs.core.http.errors;

import com.example.banque_multi_operateurs.core.http.responses.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Business rule broken, e.g. email already used. */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Void> handleBusinessError(IllegalArgumentException exception) {
        return new ErrorResponse<>(exception.getMessage(), HttpStatus.BAD_REQUEST.value(), null);
    }

    /** Request refused by @Valid: data gives the error of each invalid field. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Map<String, String>> handleInvalidRequest(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new TreeMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return new ErrorResponse<>("Invalid request", HttpStatus.BAD_REQUEST.value(), errors);
    }

    /** Body missing or not valid JSON. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse<Void> handleUnreadableBody(HttpMessageNotReadableException exception) {
        return new ErrorResponse<>("Malformed JSON body", HttpStatus.BAD_REQUEST.value(), null);
    }
}
