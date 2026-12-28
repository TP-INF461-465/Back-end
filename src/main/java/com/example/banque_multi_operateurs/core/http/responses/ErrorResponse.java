package com.example.banque_multi_operateurs.core.http.responses;

public class ErrorResponse<T> extends ApiResponse<T> {
    public ErrorResponse(String message, int code, T data) {
        super(message, code, data);
    }
}
