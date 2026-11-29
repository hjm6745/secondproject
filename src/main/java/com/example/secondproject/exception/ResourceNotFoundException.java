package com.example.secondproject.exception;

// 이 파일이 존재하는 이유 :
// IllegalArgumentException 하나로는 "요청이 잘못됨(400)"과 "대상이 없음(404)"를 구분할 수 없다.
public class ResourceNotFoundException extends RuntimeException {           // RuntimeException을 상속하는 이유:
    public ResourceNotFoundException(String message) {                      // 1. 메서드마다 throws를 쓰지 않아도 된다. 2. @Transactional은 기본적으로 RuntimeException이 나야 롤백한다.
        super(message);
    }
}
