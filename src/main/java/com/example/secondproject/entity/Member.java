package com.example.secondproject.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)      // JPA만 쓸 수 있게 권한 설정
@AllArgsConstructor(access = AccessLevel.PRIVATE)       // 생성자는 만들되, 이 클래스 안에서만 쓰게 함
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String nickname;

    @Enumerated(EnumType.STRING)    // enum을 DB에 USER라는 문자열로 저장하는 설정
    @Column(nullable = false)
    private Role role;

    public static Member create(String email, String encodedPassword, String nickname){
        return new Member(null, email, encodedPassword, nickname, Role.USER);
    }
}
