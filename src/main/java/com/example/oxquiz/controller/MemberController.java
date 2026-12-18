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
    // GET /member/join 요청이 들어오면 회원가입 페이지를 보여 줍니다.
    @GetMapping("/join")
    public String joinForm() {

        return "/join";
    }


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

/*
package com.example.oxquiz.controller;

import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.service.MemberService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 회원가입, 로그인, 로그아웃, 마이페이지, 비밀번호 변경 요청을 처리합니다.
@Controller
// final 필드인 MemberService를 생성자로 주입하는 코드를 Lombok이 자동 생성합니다.
@RequiredArgsConstructor
// 이 컨트롤러의 모든 URL은 /member로 시작합니다.
@RequestMapping("/member")
public class MemberController {

    // 회원 관련 비즈니스 로직은 MemberService에 맡깁니다.
    private final MemberService memberService;

    // 회원가입 화면
    // GET /member/join 요청이 들어오면 회원가입 페이지를 보여 줍니다.
    @GetMapping("/join")
    public String joinForm() {
        return "member/join";
    }

    // 회원가입 처리
    // 회원가입 폼에서 입력한 아이디, 비밀번호, 비밀번호 확인 값을 받습니다.
    @PostMapping("/join")
    public String join(
            @RequestParam String loginId,           // 사용자가 입력한 로그인 아이디
            @RequestParam String password,          // 사용자가 입력한 비밀번호
            @RequestParam String passwordConfirm,   // 비밀번호 확인 입력값
            RedirectAttributes ra                    // 페이지 이동 후 메시지를 전달하는 객체
    ) {
        try {
            // 비밀번호와 비밀번호 확인 값이 서로 같은지 먼저 검사합니다.
            if (!password.equals(passwordConfirm)) {
                // 서로 다르면 예외를 발생시켜 catch 구문에서 오류 메시지를 처리합니다.
                throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
            }

            // 입력값이 일치하면 서비스에 회원가입 처리를 요청합니다.
            // 실제 중복 아이디 검사와 비밀번호 암호화, 회원 저장은 서비스에서 수행합니다.
            memberService.join(loginId, password);

            // 가입 신청은 완료되었지만 관리자 승인 후 이용할 수 있다는 안내를 전달합니다.
            ra.addFlashAttribute(
                    "message",
                    "가입 신청이 완료되었습니다. 관리자 승인 후 이용할 수 있습니다."
            );

            // 가입 신청 후 로그인 화면으로 이동합니다.
            return "redirect:/member/login";

        } catch (IllegalArgumentException e) {
            // 비밀번호 불일치, 중복 아이디 등 서비스에서 발생한 오류를 화면에 전달합니다.
            ra.addFlashAttribute("error", e.getMessage());

            // 오류가 발생하면 회원가입 화면으로 돌아갑니다.
            return "redirect:/member/join";
        }
    }

    // 로그인 화면
    // GET /member/login 요청이 들어오면 로그인 페이지를 보여 줍니다.
    @GetMapping("/login")
    public String loginForm() {
        return "member/login";
    }

    // 로그인 처리
    // 사용자가 입력한 아이디와 비밀번호를 확인합니다.
    @PostMapping("/login")
    public String login(
            @RequestParam String loginId,       // 로그인 아이디
            @RequestParam String password,      // 입력한 비밀번호
            HttpSession session,                // 로그인 성공 정보를 저장할 세션
            RedirectAttributes ra               // 로그인 실패 메시지 전달용 객체
    ) {
        try {
            // 서비스에서 아이디와 비밀번호를 검증합니다.
            // 검증에 성공하면 화면에 전달할 회원 정보 DTO가 반환됩니다.
            MemberDto member = memberService.login(loginId, password);

            // 로그인한 회원 정보를 세션에 저장합니다.
            // 이후 인터셉터와 다른 컨트롤러에서 로그인 여부 및 회원 정보를 확인할 수 있습니다.
            session.setAttribute("loginMember", member);

            // 회원 권한이 ADMIN이면 관리자 퀴즈 관리 화면으로 이동합니다.
            // 그 외 일반 회원은 마이페이지로 이동합니다.
            return member.role().name().equals("ADMIN")
                    ? "redirect:/admin/quiz"
                    : "redirect:/member/my-page";

        } catch (IllegalArgumentException e) {
            // 아이디 또는 비밀번호가 올바르지 않는 등 로그인 검증에 실패한 경우입니다.
            ra.addFlashAttribute("error", e.getMessage());

            // 오류 메시지를 전달하고 로그인 화면으로 돌아갑니다.
            return "redirect:/member/login";
        }
    }

    // 로그아웃 처리
    // GET /member/logout 요청이 들어오면 현재 세션을 종료합니다.
    @GetMapping("/logout")
    public String logout(HttpSession session) {

        // 세션에 저장된 로그인 정보 등 모든 세션 데이터를 제거합니다.
        // 이후 보호된 페이지에 접근하려면 다시 로그인해야 합니다.
        session.invalidate();

        // 로그아웃 후 메인 화면으로 이동합니다.
        return "redirect:/";
    }

    // 마이페이지 화면
    // 로그인한 회원의 기본 정보와 통계를 보여 줍니다.
    @GetMapping("/my-page")
    public String myPage(HttpSession session, Model model) {

        // 세션에 저장된 로그인 회원 정보를 가져옵니다.
        // 로그인 인터셉터가 먼저 실행되므로 정상적인 접근이라면 회원 정보가 존재합니다.
        MemberDto login = (MemberDto) session.getAttribute("loginMember");

        // 회원 ID를 이용해 화면에 표시할 회원 DTO를 조회합니다.
        model.addAttribute("member", memberService.getMember(login.id()));

        // 회원 엔티티도 조회하여 엔티티에 포함된 추가 정보(예: 정답/오답 통계)를 화면에 전달합니다.
        model.addAttribute("memberEntity", memberService.findEntity(login.id()));

        // member/my-page.html 화면을 반환합니다.
        return "member/my-page";
    }

    // 회원 본인의 비밀번호 변경 처리
    // 마이페이지의 비밀번호 변경 폼에서 새 비밀번호를 전달받습니다.
    @PostMapping("/password")
    public String password(
            @RequestParam String password,      // 사용자가 새로 입력한 비밀번호
            HttpSession session,                // 현재 로그인 회원을 확인할 세션
            RedirectAttributes ra               // 변경 결과 메시지 전달용 객체
    ) {
        try {
            // 세션에서 현재 로그인한 회원 정보를 가져옵니다.
            MemberDto login = (MemberDto) session.getAttribute("loginMember");

            // 로그인한 회원의 ID와 새 비밀번호를 서비스에 전달합니다.
            // 서비스에서 비밀번호 조건을 검사하고 암호화하여 저장합니다.
            memberService.changePassword(login.id(), password);

            // 변경 성공 메시지를 마이페이지로 전달합니다.
            ra.addFlashAttribute("message", "비밀번호가 변경되었습니다.");

        } catch (IllegalArgumentException e) {
            // 비밀번호 조건 오류 등 변경 과정에서 발생한 문제를 화면에 전달합니다.
            ra.addFlashAttribute("error", e.getMessage());
        }

        // 비밀번호 변경 후 마이페이지로 돌아갑니다.
        return "redirect:/member/my-page";
    }
}

 */
