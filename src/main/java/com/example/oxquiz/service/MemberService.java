package com.example.oxquiz.service;

import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.entity.Member;
import com.example.oxquiz.entity.MemberStatus;
import com.example.oxquiz.entity.RoleType;
import com.example.oxquiz.repository.MemberRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 입력값과 중복 아이디를 검사한 뒤 승인 대기 상태로 저장합니다.
    public void join(MemberDto dto){
        // 아이디 중복 확인
        if(memberRepository.existsByLoginId(dto.getLoginId())){
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        Member member = new Member();
        member.setLoginId(dto.getLoginId());
        member.setPassword(passwordEncoder.encode(dto.getPassword()));
        // 기본 USER 권한
        member.setRole(RoleType.USER);
        // 기본 미승인 상태
        member.setStatus(MemberStatus.PENDING);
        member.setAnswerTrue(0);
        member.setAnswerFalse(0);

        memberRepository.save(member);
    }

    // 로그인
    public Optional<MemberDto> login(String loginId, String rawPassword){
        // 아이디가 null일 경우
        Optional<Member> memberOpt = memberRepository.findByLoginId(loginId);
        if(memberOpt.isEmpty()){
            return Optional.empty();
        }

        // 비밀번호 틀릴 경우
        Member member = memberOpt.get();
        if(!passwordEncoder.matches(rawPassword, member.getPassword())){
            return Optional.empty();
        }
        // 로그인 성공
        return Optional.of(MemberDto.toDto(member));
    }

    @Transactional
    // 비밀번호 변경
    public boolean updatePassword(String loginId, String currentPassword, String newPassword) {
        // 아이디가 null일 경우
        Optional<Member> memberOpt = memberRepository.findByLoginId(loginId);
        if (memberOpt.isEmpty()) {
            return false;
        }

        // 현재 비밀번호 틀릴 경우
        Member member = memberOpt.get();
        if (!passwordEncoder.matches(currentPassword, member.getPassword())) {
            return false;
        }
        // 비밀번호 변경 성공
        member.setPassword(passwordEncoder.encode(newPassword));
        return true;
    }

    // 마이페이지 조회
    public Optional<MemberDto> getMyPage(String loginId) {
        Optional<Member> memberOpt = memberRepository.findByLoginId(loginId);
        if (memberOpt.isEmpty()) {
            return Optional.empty();
        }

        Member member = memberOpt.get();
        MemberDto dto = MemberDto.toDto(member);
        return Optional.of(dto);
    }
}

/*package com.example.oxquiz.service;
import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.entity.*;
import com.example.oxquiz.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
// 회원 가입, 로그인, 승인, 비밀번호 변경 및 정답 통계를 처리합니다.
@Service @RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    // 회원 가입: 입력값과 중복 아이디를 검사한 뒤 승인 대기 상태로 저장합니다.
    @Transactional public void join(String loginId, String password) {
        if (loginId == null || loginId.isBlank() || password == null || password.isBlank())
            throw new IllegalArgumentException("아이디와 비밀번호를 입력하세요.");
        if (memberRepository.existsByLoginId(loginId.trim()))
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        memberRepository.save(new Member(loginId.trim(), password, RoleType.USER, MemberStatus.PENDING, passwordEncoder));
    }
    // 로그인: 아이디 조회 후 암호화된 비밀번호와 입력값을 비교합니다.
    //  @Transactional여러 개의 데이터베이스 작업을 진행하다가 중간에 오류가 발생하면
    //  이전 상태로 되돌릴 수 있도록 해주는 기능
    @Transactional(readOnly = true) public MemberDto login(String loginId, String password) {
        Member m = memberRepository.findByLoginId(loginId).orElseThrow(() -> new IllegalArgumentException("아이디 또는 비밀번호가 틀렸습니다."));
        if (!m.passwordMatches(password, passwordEncoder)) throw new IllegalArgumentException("아이디 또는 비밀번호가 틀렸습니다.");
        return MemberDto.from(m);
    }
    // 회원 ID로 엔티티를 조회합니다. 회원이 없으면 예외를 발생시킵니다.
    @Transactional(readOnly = true) public Member findEntity(Long id) {
        return memberRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
    }
    @Transactional(readOnly = true) public MemberDto getMember(Long id) {
        return MemberDto.from(findEntity(id)); }
    // 비밀번호 길이를 확인하고 새 비밀번호를 암호화하여 변경합니다.
    @Transactional public void changePassword(Long id, String password) {
        if(password == null || password.length() < 4)
            throw new IllegalArgumentException("비밀번호는 4자 이상 입력하세요.");
        findEntity(id).changePassword(password, passwordEncoder);
    }
    // 관리자가 선택한 회원의 가입 상태를 승인합니다.
    @Transactional public void approve(Long id) { findEntity(id).approve(); }
    @Transactional(readOnly = true) public List<MemberDto> getAll() { return memberRepository.findAll().stream().map(MemberDto::from).toList();
    }
    // 퀴즈 결과에 따라 회원의 정답 또는 오답 횟수를 누적합니다.
    @Transactional public void recordAnswer(Long id, boolean correct) { Member m = findEntity(id); if(correct) m.addCorrect(); else m.addWrong();
    }
}*/

