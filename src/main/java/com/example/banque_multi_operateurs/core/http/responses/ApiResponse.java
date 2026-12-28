package com.example.banque_multi_operateurs.core.http.responses;

public abstract class ApiResponse<T> {
    private final String message;
    private final int code;
    private final T data;

    protected ApiResponse(String message, int code, T data) {
        this.message = message;
        this.code = code;
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public int getCode() {
        return code;
    }

    public T getData() {
        return data;
    }
}
