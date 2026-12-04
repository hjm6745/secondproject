package com.example.secondproject.exception;

// 이메일 중복을 비교하는 클래스
public class DuplicateResourceException extends RuntimeException{
    public DuplicateResourceException(String message){
        super(message);
    }
}
