package com.example.oxquiz.controller;

import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.entity.RoleType;
import com.example.oxquiz.service.MemberService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {
    private static final String LOGIN_MEMBER = "loginMember";
    private final MemberService memberService;

    // 1. 회원가입 화면
    @GetMapping("/join")
    public String joinForm(Model model) {
        model.addAttribute("memberDto", new MemberDto());
        return "/join";
    }

    // 2. 회원가입 처리 (USER + PENDING, 비밀번호 암호화)
    @PostMapping("/join")
    public String join(@ModelAttribute MemberDto memberDto,
                       RedirectAttributes ra) {
        try {
            memberService.join(memberDto);
            ra.addFlashAttribute("message", "회원가입이 완료되었습니다. 로그인해 주세요.");
            return "redirect:/member/login";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/join";
        }
    }

    // 3. 로그인 화면
    @GetMapping("/login")
    public String loginForm() {
        return "member/login";
    }

    // 4. 로그인 처리
    @PostMapping("/login")
    public String login(@RequestParam String loginId,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes ra) {

        Optional<MemberDto> loginMemberOpt = memberService.login(loginId, password);

        if (loginMemberOpt.isEmpty()) {
            ra.addFlashAttribute("error", "아이디 또는 비밀번호가 틀렸습니다.");
            return "redirect:/member/login";
        }

        MemberDto loginMember = loginMemberOpt.get();
        session.setAttribute(LOGIN_MEMBER, loginMember);

        // 권한 ADMIN일 경우 admin 페이지로
        if (loginMember.getRole() == RoleType.ADMIN) {
            return "redirect:/admin/quiz";
        }
        // USER일 경우 my-page로
        return "redirect:/member/my-page";
    }

    // 5. 로그아웃
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/member/login";
    }

    // 6. 마이페이지 (내 정보 / 승인 상태 / 점수 / 비밀번호 수정 폼)
    @GetMapping("/my-page")
    public String myPage(HttpSession session,
                         Model model,
                         RedirectAttributes ra) {
        MemberDto sessionMember = (MemberDto) session.getAttribute(LOGIN_MEMBER);
        // my-page 직접 접근 차단
        if (sessionMember == null) {
            return "redirect:/member/login";
        }

        Optional<MemberDto> myInfoOpt = memberService.getMyPage(sessionMember.getLoginId());
        if (myInfoOpt.isEmpty()) {
            ra.addFlashAttribute("error", "회원 정보를 찾을 수 없습니다.");
            return "redirect:/member/login";
        }

        model.addAttribute("member", myInfoOpt.get());
        return "member/my-page";
    }

    // 7. 내 비밀번호 수정
    @PostMapping("/password")
    public String updatePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session,
                                 RedirectAttributes ra) {

        MemberDto sessionMember = (MemberDto) session.getAttribute(LOGIN_MEMBER);
        // 비밀번호 수정 페이지 직접 접근 차단
        if (sessionMember == null) {
            return "redirect:/member/login";
        }

        boolean updated = memberService.updatePassword(
                sessionMember.getLoginId(),
                currentPassword,
                newPassword
        );

        if (!updated) {
            ra.addFlashAttribute("error", "현재 비밀번호가 일치하지 않습니다.");
            return "redirect:/member/my-page";
        }

        ra.addFlashAttribute("message", "비밀번호가 변경되었습니다.");
        return "redirect:/member/my-page";
    }
}
