package com.example.oxquiz.controller;
import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.dto.QuizDto;
import com.example.oxquiz.service.MemberService;
import com.example.oxquiz.service.QuizService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequiredArgsConstructor @RequestMapping("/admin")
public class AdminController {
    private final QuizService quizService; private final MemberService memberService;
    @GetMapping("/quiz") public String quizList(Model model){model.addAttribute("quizzes",quizService.list());return "quiz/list";}
    @PostMapping("/quiz/insert") public String insert(@RequestParam String content,@RequestParam boolean answer,HttpSession session,RedirectAttributes ra){try{MemberDto m=(MemberDto)session.getAttribute("loginMember");quizService.insert(content,answer,m.loginId());ra.addFlashAttribute("message","문제가 등록되었습니다.");}catch(IllegalArgumentException e){ra.addFlashAttribute("error",e.getMessage());}return "redirect:/admin/quiz";}
    @GetMapping("/quiz/{id}") public String edit(@PathVariable Long id,Model model){model.addAttribute("quiz",quizService.get(id));return "quiz/update";}
    @PostMapping("/quiz/update") public String update(@RequestParam Long id,@RequestParam String content,@RequestParam boolean answer,HttpSession session,RedirectAttributes ra){try{MemberDto m=(MemberDto)session.getAttribute("loginMember");quizService.update(id,content,answer,m.loginId());ra.addFlashAttribute("message","문제가 수정되었습니다.");}catch(IllegalArgumentException e){ra.addFlashAttribute("error",e.getMessage());}return "redirect:/admin/quiz";}
    @PostMapping("/quiz/delete") public String delete(@RequestParam Long id,RedirectAttributes ra){quizService.delete(id);ra.addFlashAttribute("message","문제가 삭제되었습니다.");return "redirect:/admin/quiz";}
    @GetMapping("/members") public String members(Model model){model.addAttribute("members",memberService.getAll());return "admin/member-list";}
    @PostMapping("/member/approve") public String approve(@RequestParam Long id,RedirectAttributes ra){memberService.approve(id);ra.addFlashAttribute("message","회원이 승인되었습니다.");return "redirect:/admin/members";}
    @PostMapping("/member/password") public String resetPassword(@RequestParam Long id,@RequestParam String password,RedirectAttributes ra){try{memberService.changePassword(id,password);ra.addFlashAttribute("message","비밀번호가 변경되었습니다.");}catch(IllegalArgumentException e){ra.addFlashAttribute("error",e.getMessage());}return "redirect:/admin/members";}
}
