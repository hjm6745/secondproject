package com.example.secondproject.service;

import com.example.secondproject.dto.SignupRequest;
import com.example.secondproject.dto.SignupResponse;
import com.example.secondproject.entity.Member;
import com.example.secondproject.exception.DuplicateResourceException;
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

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.email())) {      // record는 getEmail()이 아니라 email()
            throw new DuplicateResourceException("이미 가입된 이메일입니다.");
        }
        String encoded = passwordEncoder.encode(request.password());    // 평문 비밀번호는 절대 저장 X
        Member member = Member.create(request.email(), encoded, request.nickname());
        return SignupResponse.from(memberRepository.save(member));
    }
}
