package com.example.oxquiz.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.security.crypto.password.PasswordEncoder;

@Entity
@Table(name="member")
@Data
public class Member extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "loginId", unique = true, nullable = false)
    private String loginId;
    @Column(name = "password", nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    private RoleType role;
    @Enumerated(EnumType.STRING)
    private MemberStatus status;
    private Integer answerTrue = 0;
    private Integer answerFalse = 0;

    // root 계정 생성자
    public Member(String loginId, String password, RoleType role, MemberStatus status, PasswordEncoder passwordEncoder) {
        this.loginId = loginId;
        this.password = password;
        this.role = role;
        this.status = status;
    }
}
