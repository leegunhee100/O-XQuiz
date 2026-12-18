package com.example.oxquiz.repository;


import com.example.oxquiz.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // root 계정 생성 전, 존재하는지 확인
    boolean existsByLoginId(String loginId);

    Optional<Member> findByLoginId(String loginId);
}
