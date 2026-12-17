package com.example.oxquiz;

import com.example.oxquiz.entity.Member;
import com.example.oxquiz.entity.MemberStatus;
import com.example.oxquiz.entity.RoleType;
import com.example.oxquiz.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class AdminInsertTest {
    @Autowired MemberRepository memberRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Test void insertRootAdminOnce() {
        if (!memberRepository.existsByLoginId("root")) {
            memberRepository.save(
                    new Member("root", "admin", RoleType.ADMIN, MemberStatus.APPROVED, passwordEncoder));
        }
    }
}
