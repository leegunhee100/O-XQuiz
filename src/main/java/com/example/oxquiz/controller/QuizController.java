package com.example.oxquiz.controller;

import com.example.oxquiz.dto.QuizDto;
import com.example.oxquiz.dto.QuizDto.AnswerResult;
import com.example.oxquiz.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 일반 회원의 퀴즈 플레이와 정답 확인을 담당하는 컨트롤러입니다.

@Controller
@RequiredArgsConstructor
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;

    // 퀴즈 플레이 화면

    // GET /quiz/play
    
    @GetMapping("/play")
    public String play(Model model) {

        // DB에서 무작위 퀴즈 한 건을 가져옵니다.
        QuizDto.QuestionOnly quiz = quizService.getRandomQuiz();

        // 출제할 문제가 있는지 확인합니다.
        model.addAttribute("empty", quiz == null);

        // 화면에 퀴즈 정보를 전달합니다.
        model.addAttribute("quiz", quiz);

        return "quiz/play";
    }

    // 사용자가 선택한 O/X 답안 확인
    // POST /quiz/check
    @PostMapping("/check")
    public String checkAnswer(
            @RequestParam Long quizId,
            @RequestParam Boolean answer,
            RedirectAttributes redirectAttributes
    ) {

        // 사용자가 제출한 답과 DB의 정답을 비교합니다.
        AnswerResult result = quizService.checkAnswer(quizId, answer);

        // 회원별 정답/오답 통계 처리는 담당 팀원 기능과 연결할 위치입니다.
        // 현재는 다른 팀원 담당이므로 구현하지 않습니다.

        // 정답 여부를 결과 화면에 전달합니다.
        redirectAttributes.addFlashAttribute(
                "correct", result.correct()
        );

        // 사용자가 선택한 답을 O 또는 X로 변환합니다.
        redirectAttributes.addFlashAttribute(
                "userAnswer", answer ? "O" : "X"
        );

        // 정답 해설을 결과 화면에 전달합니다.
        redirectAttributes.addFlashAttribute(
                "explanation", result.explanation()
        );

        return "redirect:/quiz/result";
    }

    // 퀴즈 결과 화면
    // GET /quiz/result
    @GetMapping("/result")
    public String result() {
        return "quiz/result";
    }
}