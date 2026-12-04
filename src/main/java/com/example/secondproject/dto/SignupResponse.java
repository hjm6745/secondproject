package com.example.secondproject.dto;

import com.example.secondproject.entity.Member;

public record SignupResponse(Long id, String email, String nickname) {
    public static SignupResponse from(Member member) {
        return new SignupResponse(member.getId(), member.getEmail(), member.getNickname());
    }
}
