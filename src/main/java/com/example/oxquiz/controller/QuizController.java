//package com.example.oxquiz.controller;
//
//import com.example.oxquiz.dto.QuizDto;
//import com.example.oxquiz.dto.QuizDto.AnswerResult;
//import com.example.oxquiz.service.QuizService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//// 일반 회원의 퀴즈 플레이와 정답 확인을 담당하는 컨트롤러입니다.
//
//@Controller
//@RequiredArgsConstructor
//@RequestMapping("/quiz")
//public class QuizController {
//
//    private final QuizService quizService;
//
//    // 퀴즈 플레이 화면
//
//    // GET /quiz/play
//
//    @GetMapping("/play")
//    public String play(Model model) {
//
//        // DB에서 무작위 퀴즈 한 건을 가져옵니다.
//        QuizDto.QuestionOnly quiz = quizService.getRandomQuiz();
//

//        *** 가져운 문제가 null 일때 문제가 없는 상황이 없음
//        // 출제할 문제가 있는지 확인합니다.
//        model.addAttribute("empty", quiz == null);
//
//        // 화면에 퀴즈 정보를 전달합니다.
//        model.addAttribute("quiz", quiz);
//
//        return "quiz/play";
//    }
//
//    // 사용자가 선택한 O/X 답안 확인
//    // POST /quiz/check
//    @PostMapping("/check")
//    public String checkAnswer(
//            @RequestParam Long quizId,
//            @RequestParam Boolean answer,
//            RedirectAttributes redirectAttributes
//    ) {
//        ** 여기에 현제 로그인한 회원정보를 안가져옴
//          MemberDto member = (MemberDto) session.getAttribute("loginMember"); 필요
//        // 사용자가 제출한 답과 DB의 정답을 비교합니다.
//        아래 이거 보다는 먼저 결과를 확인 해야기 떄문에 boolean 함수를 사용해서 ture, false를 출력
//          AnswerResult result = quizService.checkAnswer(quizId, answer);
//          boolean correct = quizService.check(id, answer);
//
//        // 회원별 정답/오답 통계 처리는 담당 팀원 기능과 연결할 위치입니다.
//        // 현재는 다른 팀원 담당이므로 구현하지 않습니다.
//
//        // 정답 여부를 결과 화면에 전달합니다.
//        redirectAttributes.addFlashAttribute(
//                "correct", result.correct()
//        );
//
//        // 사용자가 선택한 답을 O 또는 X로 변환합니다.
//        redirectAttributes.addFlashAttribute(
//                "userAnswer", answer ? "O" : "X"
//        );
//
//        // 정답 해설을 결과 화면에 전달합니다. ** 여기서는 그냥 결과화면으로 가면 끝
//        redirectAttributes.addFlashAttribute(
//                "explanation", result.explanation()
//        );
//
//        return "redirect:/quiz/result";
//    }
//
//    // 퀴즈 결과 화면
//    // GET /quiz/result
//    @GetMapping("/result")
//    public String result() {
//        return "quiz/result";
//    }  결과화면에 만약 표시할값이 없을때 를 위해 null값일때 퀴즈화면으로 돌려야 되는데 없음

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

// 일반 회원이 퀴즈를 풀고 정답 결과를 확인하는 요청을 처리하는 컨트롤러입니다.
@Controller
// final 필드인 서비스 객체를 생성자로 자동 주입합니다.
@RequiredArgsConstructor
// 이 컨트롤러의 모든 URL은 /quiz로 시작합니다.
@RequestMapping("/quiz")
public class QuizController {

    // 퀴즈 조회와 정답 확인을 담당하는 서비스입니다.
    private final QuizService quizService;

    // 퀴즈를 푼 회원의 정답/오답 통계를 기록하는 서비스입니다.
    private final MemberService memberService;

    // 퀴즈 플레이 화면
    // GET /quiz/play 요청이 들어오면 무작위 문제 한 개를 출제합니다.
    @GetMapping("/play")
    public String play(Model model) {

        // 서비스에서 DB에 저장된 문제 중 무작위 퀴즈 한 개를 가져옵니다.
        QuizDto quiz = quizService.random();

        // 가져온 문제가 null이면 출제할 문제가 없는 상태입니다.
        if (quiz == null) {
            // HTML 화면에서 문제 없음 안내를 표시할 수 있도록 empty 값을 전달합니다.
            model.addAttribute("empty", true);

            // 문제 데이터가 없어도 플레이 화면으로 이동하여 안내를 보여 줍니다.
            return "quiz/play";
        }

        // 조회한 문제를 quiz라는 이름으로 화면에 전달합니다.
        // 화면에서는 문제 내용과 문제 ID 등을 사용해 O/X 답안을 제출합니다.
        model.addAttribute("quiz", quiz);

        // quiz/play.html 화면을 반환합니다.
        return "quiz/play";
    }

    // 사용자가 선택한 O/X 답안 확인
    // POST /quiz/check 요청으로 문제 ID와 사용자의 선택값을 전달받습니다.
    @PostMapping("/check")
    public String check(
            @RequestParam Long id,              // 사용자가 푼 퀴즈의 고유 번호
            @RequestParam boolean answer,       // 사용자가 선택한 답(true=O, false=X)
            HttpSession session,                // 로그인 회원 정보를 가져올 세션
            RedirectAttributes ra               // 결과 화면으로 값을 전달하는 객체
    ) {
        // 현재 로그인한 회원 정보를 세션에서 가져옵니다.
        MemberDto member = (MemberDto) session.getAttribute("loginMember");

        // 사용자의 선택값과 DB에 저장된 정답을 비교합니다.
        // 결과가 true이면 정답, false이면 오답입니다.
        boolean correct = quizService.check(id, answer);

        // 정답 여부를 회원 통계에 반영합니다.
        // 정답이면 정답 수를, 오답이면 오답 수를 증가시킵니다.
        memberService.recordAnswer(member.id(), correct);

        // 정답 여부를 리다이렉트 이후 결과 화면에서 사용할 수 있도록 전달합니다.
        ra.addFlashAttribute("correct", correct);

        // 사용자가 선택했던 답을 O 또는 X 문자로 바꾸어 결과 화면에 전달합니다.
        ra.addFlashAttribute("selected", answer ? "O" : "X");

        // 결과 화면으로 이동합니다.
        return "redirect:/quiz/result";
    }

    // 퀴즈 결과 화면
    // GET /quiz/result 요청에서 직전 요청이 전달한 정답 여부를 받습니다.
    @GetMapping("/result")
    public String result(
            @ModelAttribute("correct") Boolean correct, // 직전 요청에서 전달한 정답 여부
            Model model                                 // 결과 화면에 데이터를 전달하는 객체
    ) {
        // 결과 정보 없이 주소를 직접 입력해 접근한 경우입니다.
        // 결과 화면에 표시할 값이 없으므로 퀴즈 화면으로 돌려보냅니다.
        if (correct == null) {
            return "redirect:/quiz/play";
        }

        // 정답 여부를 결과 페이지에서 사용할 수 있도록 Model에 담습니다.
        model.addAttribute("correct", correct);

        // quiz/result.html 화면을 반환합니다.
        return "quiz/result";
    }
}
