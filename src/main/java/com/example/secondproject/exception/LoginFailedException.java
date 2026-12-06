package com.example.secondproject.exception;

// 로그인 실패 -> 400 Unauthorized
public class LoginFailedException extends RuntimeException {
    public LoginFailedException(String message) {
        super(message);
    }
}
