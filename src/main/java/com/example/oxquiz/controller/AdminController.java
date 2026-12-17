package com.example.oxquiz.controller;

import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.service.MemberService;
import com.example.oxquiz.service.QuizService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 관리자 페이지에서 퀴즈와 회원을 관리하는 요청을 처리하는 컨트롤러입니다.
@Controller
// final 필드인 서비스 객체를 생성자로 자동 주입합니다.
@RequiredArgsConstructor
// 이 컨트롤러의 모든 URL은 /admin으로 시작합니다.
@RequestMapping("/admin")
public class AdminController {

    // 퀴즈 등록, 조회, 수정, 삭제 기능을 담당하는 서비스입니다.
    private final QuizService quizService;

    // 회원 목록 조회, 승인, 비밀번호 변경 기능을 담당하는 서비스입니다.
    private final MemberService memberService;

    // 관리자 퀴즈 목록 화면
    // GET /admin/quiz 요청이 들어오면 실행됩니다.
    @GetMapping("/quiz")
    public String quizList(Model model) {

        // DB에 저장된 전체 퀴즈 목록을 조회합니다.
        // model에 quizzes라는 이름으로 담으면 HTML에서 목록을 사용할 수 있습니다.
        model.addAttribute("quizzes", quizService.list());

        // quiz/list.html 화면으로 이동합니다.
        return "quiz/list";
    }

    // 퀴즈 등록 처리
    // POST /admin/quiz/insert 요청으로 문제 내용과 정답을 전달받습니다.
    @PostMapping("/quiz/insert")
    public String insert(
            @RequestParam String content,       // 등록할 문제 내용
            @RequestParam boolean answer,       // 문제의 정답(true=O, false=X)
            HttpSession session,                // 현재 로그인한 사용자 정보가 저장된 세션
            RedirectAttributes ra               // 리다이렉트 후 화면에 메시지를 전달하는 객체
    ) {
        try {
            // 로그인할 때 세션에 저장해 둔 회원 정보를 가져옵니다.
            MemberDto member = (MemberDto) session.getAttribute("loginMember");

            // 문제 내용, 정답, 작성자 아이디를 서비스에 전달하여 문제를 등록합니다.
            quizService.insert(content, answer, member.loginId());

            // 등록 성공 메시지를 다음 페이지로 이동한 뒤 한 번 표시하도록 저장합니다.
            ra.addFlashAttribute("message", "문제가 등록되었습니다.");

        } catch (IllegalArgumentException e) {
            // 서비스에서 입력값 검증 등에 실패하면 오류 내용을 화면에 전달합니다.
            ra.addFlashAttribute("error", e.getMessage());
        }

        // 처리 결과와 관계없이 퀴즈 목록으로 돌아갑니다.
        return "redirect:/admin/quiz";
    }

    // 퀴즈 수정 화면
    // GET /admin/quiz/{id} 요청에서 URL의 id 값을 전달받습니다.
    @GetMapping("/quiz/{id}")
    public String edit(@PathVariable Long id, Model model) {

        // 해당 ID의 퀴즈 정보를 조회하여 화면에 전달합니다.
        // 수정 화면에서는 기존 문제 내용과 정답을 미리 보여 줄 수 있습니다.
        model.addAttribute("quiz", quizService.get(id));

        // quiz/update.html 수정 화면을 반환합니다.
        return "quiz/update";
    }

    // 퀴즈 수정 처리
    // 수정 화면에서 전송한 문제 ID, 내용, 정답을 전달받습니다.
    @PostMapping("/quiz/update")
    public String update(
            @RequestParam Long id,              // 수정할 퀴즈의 고유 번호
            @RequestParam String content,       // 변경할 문제 내용
            @RequestParam boolean answer,       // 변경할 정답
            HttpSession session,                // 로그인한 관리자 정보 확인용 세션
            RedirectAttributes ra               // 결과 메시지 전달용 객체
    ) {
        try {
            // 세션에서 현재 로그인한 회원 정보를 가져옵니다.
            MemberDto member = (MemberDto) session.getAttribute("loginMember");

            // 퀴즈 ID와 수정할 데이터, 작성자 정보를 서비스에 전달합니다.
            quizService.update(id, content, answer, member.loginId());

            // 수정이 완료되면 성공 메시지를 전달합니다.
            ra.addFlashAttribute("message", "문제가 수정되었습니다.");

        } catch (IllegalArgumentException e) {
            // 문제를 찾지 못했거나 입력값이 올바르지 않으면 오류 메시지를 전달합니다.
            ra.addFlashAttribute("error", e.getMessage());
        }

        // 수정 후 퀴즈 목록 화면으로 이동합니다.
        return "redirect:/admin/quiz";
    }

    // 퀴즈 삭제 처리
    // POST /admin/quiz/delete 요청으로 삭제할 문제 ID를 받습니다.
    @PostMapping("/quiz/delete")
    public String delete(
            @RequestParam Long id,              // 삭제 대상 퀴즈의 고유 번호
            RedirectAttributes ra               // 삭제 결과 메시지 전달용 객체
    ) {
        // 서비스에 ID를 전달하여 해당 퀴즈를 삭제합니다.
        quizService.delete(id);

        // 삭제 완료 메시지를 다음 화면에 전달합니다.
        ra.addFlashAttribute("message", "문제가 삭제되었습니다.");

        // 삭제 후 목록으로 돌아갑니다.
        return "redirect:/admin/quiz";
    }

    // 전체 회원 목록 화면
    // GET /admin/members 요청이 들어오면 실행됩니다.
    @GetMapping("/members")
    public String members(Model model) {

        // 회원 서비스에서 전체 회원 목록을 조회합니다.
        // 조회 결과를 members라는 이름으로 HTML 화면에 전달합니다.
        model.addAttribute("members", memberService.getAll());

        // admin/member-list.html 화면을 반환합니다.
        return "admin/member-list";
    }

    // 회원 가입 승인 처리
    // 관리자가 회원 목록에서 승인 버튼을 누르면 호출됩니다.
    @PostMapping("/member/approve")
    public String approve(
            @RequestParam Long id,              // 승인할 회원의 고유 번호
            RedirectAttributes ra               // 처리 결과 메시지 전달용 객체
    ) {
        // 해당 회원의 상태를 승인 완료 상태로 변경합니다.
        memberService.approve(id);

        // 승인 완료 메시지를 회원 목록 화면에 전달합니다.
        ra.addFlashAttribute("message", "회원이 승인되었습니다.");

        // 회원 목록으로 돌아갑니다.
        return "redirect:/admin/members";
    }

    // 관리자가 회원의 비밀번호를 변경하는 기능
    // POST /admin/member/password 요청으로 회원 ID와 새 비밀번호를 받습니다.
    @PostMapping("/member/password")
    public String resetPassword(
            @RequestParam Long id,              // 비밀번호를 변경할 회원의 고유 번호
            @RequestParam String password,      // 관리자가 입력한 새 비밀번호
            RedirectAttributes ra               // 처리 결과 메시지 전달용 객체
    ) {
        try {
            // 회원 서비스에서 새 비밀번호 검증 및 암호화 후 저장합니다.
            memberService.changePassword(id, password);

            // 변경 성공 메시지를 전달합니다.
            ra.addFlashAttribute("message", "비밀번호가 변경되었습니다.");

        } catch (IllegalArgumentException e) {
            // 비밀번호 조건이 맞지 않거나 회원을 찾지 못한 경우 오류 메시지를 전달합니다.
            ra.addFlashAttribute("error", e.getMessage());
        }

        // 비밀번호 변경 후 회원 목록 화면으로 돌아갑니다.
        return "redirect:/admin/members";
    }
}
