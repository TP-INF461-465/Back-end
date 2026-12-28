package com.example.banque_multi_operateurs.core.http.responses;


public class SuccessResponse<T> extends ApiResponse<T> {
    public SuccessResponse(String message, int code, T data) {
        super(message, code, data);
    }
}
