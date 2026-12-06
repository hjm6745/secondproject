package com.example.secondproject.service;

import com.example.secondproject.config.JwtProvider;
import com.example.secondproject.dto.LoginRequest;
import com.example.secondproject.dto.SignupRequest;
import com.example.secondproject.dto.SignupResponse;
import com.example.secondproject.entity.Member;
import com.example.secondproject.exception.DuplicateResourceException;
import com.example.secondproject.exception.LoginFailedException;
import com.example.secondproject.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    private static final String LOGIN_FAILED_MESSAGE="이메일 또는 비밀번호가 올바르지 않습니다.";

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.email())) {      // record는 getEmail()이 아니라 email()
            throw new DuplicateResourceException("이미 가입된 이메일입니다.");
        }
        String encoded = passwordEncoder.encode(request.password());    // 평문 비밀번호는 절대 저장 X
        Member member = Member.create(request.email(), encoded, request.nickname());
        return SignupResponse.from(memberRepository.save(member));
    }

    @Transactional(readOnly = true)     // 조회만 수행하는 트랜잭션 (값이 바뀌지 않는다)
    public String login(LoginRequest request) {
        // 이메일로 회원 찾기
        Member member = memberRepository.findByEmail(request.email())
                .orElseThrow(() -> new LoginFailedException(LOGIN_FAILED_MESSAGE));
        // 비밀번호 비교
        if (!passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new LoginFailedException(LOGIN_FAILED_MESSAGE);
        }
        // 통과하면 토큰 발급 (subject = 회원 id, role claim 포함)
        return jwtProvider.createToken(member);
    }
}
