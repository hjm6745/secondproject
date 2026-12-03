package com.example.secondproject.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())               // 임시! 8단계에서 다시 켬
                .formLogin(form -> form.disable())     // 기본 로그인 화면 끄기
                .httpBasic(basic -> basic.disable())    // curl -u(아이디,비번을 헤더로 보내는)방식 끄기
                .sessionManagement(s ->         // 세션 안 쓰기
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth     // 권한 규칙표 작성
                        // 조회는 누구나 (GET만)
                        .requestMatchers(HttpMethod.GET, "/articles", "/articles/{id:\\d+}", "/api/articles/**").permitAll()
                        // 회원가입, 로그인
                        .requestMatchers("/signup", "/login", "/api/auth/**").permitAll()
                        // 에러화면 (막으면 진짜 에러 대신 403이 보임)
                        .requestMatchers("/error").permitAll()
                        // 나머지는 전부 로그인 필요
                        .anyRequest().authenticated()
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
