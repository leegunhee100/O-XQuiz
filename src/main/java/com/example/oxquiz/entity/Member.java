package com.example.oxquiz.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
// 회원 테이블과 연결되는 엔티티  회원 정보와 퀴즈 정답 통계를 보관하는 곳
// 여기에 Getter 추가하면 좋음
@Entity
@Table(name="member")
@Data
// @Table(name = "member") 이게 들어갔다면 DB에 있는 member에 연결되어서
// @Column의 name 지정을 굳이 할 필요가 없이 nullable로 알아서 가져와서 사용함
// 그럼 아래 @Id 쪽이 private Long id;
//    @Column(nullable = false, unique = true, length = 50)이대로 생성이 되서 간단해짐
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
    // 여기에 @Column(nullable = false) 가 들어 가야함 그래야 answerFalse가 적용이 가능함
    // 또한 Integer 가 int로 해서 정수 값으로 더해져서 더 쉽게 가능
    private Integer answerFalse = 0;

    // root 계정 생성자
    public Member(String loginId, String password, RoleType role, MemberStatus status, PasswordEncoder passwordEncoder) {
        this.loginId = loginId;
        this.password = password;
        this.role = role;
        this.status = status;
    }
}

//package com.example.oxquiz.entity;
//
//import jakarta.persistence.*;
//        import lombok.Getter;
//import lombok.NoArgsConstructor;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//// 회원 테이블과 연결되는 엔티티입니다. 회원 정보와 퀴즈 정답 통계를 보관합니다.
//@Getter
//@NoArgsConstructor
//@Entity
//@Table(name = "member") // DB member에 연결 하는 역할
//public class Member extends BaseEntity {
//    // 회원을 구분하는 기본 키입니다. DB가 번호를 자동 생성합니다.
//    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//    @Column(nullable = false, unique = true, length = 50)
//    private String loginId;
//    @Column(nullable = false)
//    // 비밀번호 원문이 아닌 암호화된 값을 저장합니다.
//    private String password;
//    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
//    private RoleType role;
//    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
//    private MemberStatus status;
//    @Column(nullable = false)
//    // 회원이 맞힌 문제 수입니다.
//    private int answerTrue = 0;
//    @Column(nullable = false)
//    // 회원이 틀린 문제 수입니다.
//    private int answerFalse = 0;
//
//    // 회원 가입 시 비밀번호를 암호화한 뒤 회원 객체를 생성합니다.
//    public Member(String loginId, String rawPassword, RoleType role, MemberStatus status, PasswordEncoder encoder) {
//        this.loginId = loginId;
//        this.password = encoder.encode(rawPassword);
//        this.role = role;
//        this.status = status;
//    }
//    // 입력한 비밀번호와 DB에 저장된 암호화 비밀번호가 같은지 검사합니다.
//    public boolean passwordMatches(String raw, PasswordEncoder encoder) {
//        return encoder.matches(raw, password);
//    }
//    // 관리자가 승인하면 회원 상태를 APPROVED로 변경합니다.
//    public void approve() {
//        this.status = MemberStatus.APPROVED;
//    }
//    // 새 비밀번호도 암호화하여 저장합니다.
//    public void changePassword(String raw, PasswordEncoder encoder) {
//        this.password = encoder.encode(raw);
//    }
//    // 정답을 맞혔을 때 정답 개수를 1 증가시킵니다.
//    public void addCorrect() {
//        this.answerTrue++;
//    }
//    // 오답을 선택했을 때 오답 개수를 1 증가시킵니다.
//    public void addWrong() {
//        this.answerFalse++;
//    }
//}
//
