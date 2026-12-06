package com.example.secondproject.api;

import com.example.secondproject.config.JwtProvider;
import com.example.secondproject.dto.LoginRequest;
import com.example.secondproject.dto.SignupRequest;
import com.example.secondproject.dto.SignupResponse;
import com.example.secondproject.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthApiController {
    private final AuthService authService;
    private final JwtProvider jwtProvider;

    @PostMapping("/api/auth/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        SignupResponse created = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        ResponseCookie cookie = tokenCookie(token, jwtProvider.getExpirationSeconds());

        // 토큰은 응답 본문(JSON)에 넣지 않고 Set-Cookie 헤더로만 보냄
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping("/api/auth/logout")
    public ResponseEntity<Void> logout() {
        // STATELESS 성질로 인해 로그인 정보를 지우는 작업이 없다.
        // 대신 같은 이름의 빈 쿠키를 Max-Age=0으로 보내 브라우저가 쿠키를 지우게 한다.
        ResponseCookie cookie = tokenCookie("", 0);
        return ResponseEntity.noContent()   // 204 응답: 성공했지만 돌려줄 본문은 없다는 뜻.
                .header(HttpHeaders.SET_COOKIE, cookie.toString())      //  서버가 브라우저에게 쿠키를 저장하라고 지시
                .build();
    }

    // 로그인 쿠키와 로그아웃 쿠키를 한 곳에서 만든다.
    // 브라우저는 이름,path,domain이 같아야 "같은 쿠키"로 보고 덮어쓴다(지운다).
    // 두 곳에서 따로 만들다가 path 하나만 달라져도 로그아웃이 안 되므로 헬퍼로 묶는다.
    private ResponseCookie tokenCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(JwtProvider.ACCESS_TOKEN_COOKIE, value)
                .httpOnly(true)     // JS로 읽을 수 없음 -> XSS로 토큰을 훔쳐 가지 못함
                .secure(false)      // true면 HTTPS에서만 전송, 로컬은 http라 false (배포 시 true로 바꿀것)
                .sameSite("Lax")    // 다른 사이트에서 보내는 POST 등에는 쿠키를 붙이지 않음 (CSRF 1차 방어)
                .path("/")          // 사이트의 모든 경로 요청에 쿠키를 보냄
                .maxAge(maxAgeSeconds)  // 쿠키 수명, 0이면 브라우저가 삭제
                .build();
    }
}
