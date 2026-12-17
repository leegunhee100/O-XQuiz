package com.example.oxquiz.controller;

import com.example.oxquiz.dto.QuizDto;
import com.example.oxquiz.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    // 문제 등록
    @PostMapping
    public ResponseEntity<QuizDto> createQuiz(
            @RequestBody QuizDto dto
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(quizService.createQuiz(dto));
    }

    // 전체 문제 목록 조회
    @GetMapping
    public ResponseEntity<List<QuizDto>> getAllQuizzes() {
        return ResponseEntity.ok(quizService.getAllQuizzes());
    }

    // 문제 하나 조회
    @GetMapping("/{id}")
    public ResponseEntity<QuizDto> getQuiz(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(quizService.getQuiz(id));
    }

    // 문제 수정
    @PutMapping("/{id}")
    public ResponseEntity<QuizDto> updateQuiz(
            @PathVariable Long id,
            @RequestBody QuizDto dto
    ) {
        return ResponseEntity.ok(
                quizService.updateQuiz(id, dto)
        );
    }

    // 문제 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(
            @PathVariable Long id
    ) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    // 랜덤 퀴즈 출제
    @GetMapping("/random")
    public ResponseEntity<QuizDto.QuestionOnly> getRandomQuiz() {
        return ResponseEntity.ok(quizService.getRandomQuiz());
    }

    // 정답 확인
    @PostMapping("/{id}/answer")
    public ResponseEntity<QuizDto.AnswerResult> checkAnswer(
            @PathVariable Long id,
            @RequestBody QuizDto.AnswerRequest request
    ) {
        return ResponseEntity.ok(
                quizService.checkAnswer(id, request.answer())
        );
    }
}