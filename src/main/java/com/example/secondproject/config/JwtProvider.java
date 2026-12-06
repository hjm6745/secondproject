package com.example.secondproject.config;

import com.example.secondproject.entity.Member;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.*;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtProvider {
    private final SecretKey key;
    private final long expirationMs;

    // @Value를 써야 해서 @RequiredArgsConstructor 대신 생성자를 직접 작성
    public JwtProvider(@Value("${jwt.secret}") String secret,
                       @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // 토큰 생성
    public String createToken(Member member) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(member.getId()))        // 토큰 주인 = 회원 id
                .claim("role", member.getRole().name())         // 7단계에서 권한으로 사용
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)                                  // 키 길이를 보고 HS256 자동 선택
                .compact();
    }

    // 검증 + 내용 꺼내기 (위조, 만료면 JwtException 발생)
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // 필터에서 쓰기 편하게 true/false로
    public boolean validate(String token) {
        try {
            parseClaims(token);
            return true;
        }catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 토큰을 담을 쿠키 이름
    public static final String ACCESS_TOKEN_COOKIE = "accessToken";
    // 쿠키의 만료시간
    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }
}
