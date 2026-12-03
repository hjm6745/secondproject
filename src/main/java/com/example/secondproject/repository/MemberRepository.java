package com.example.secondproject.repository;

import com.example.secondproject.entity.Member;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface MemberRepository extends CrudRepository<Member, Long> {
    Optional<Member> findByEmail(String email);     // 로그인할 때 사용
    boolean existsByEmail(String email);            // 회원가입 중복 확인에 사용
}
