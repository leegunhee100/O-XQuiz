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

    // 회원가입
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
