package com.example.oxquiz.dto;

import com.example.oxquiz.entity.Quiz;

public record QuizDto(
        Long id,
        String question,
        Boolean answer,
        String explanation
) {

    public static QuizDto from(Quiz quiz) {
        return new QuizDto(
                quiz.getId(),
                quiz.getQuestion(),
                quiz.getAnswer(),
                quiz.getExplanation()
        );
    }

    // 랜덤 퀴즈 출제 시 정답을 숨기기 위한 DTO
    public record QuestionOnly(
            Long id,
            String question
    ) {
        public static QuestionOnly from(Quiz quiz) {
            return new QuestionOnly(
                    quiz.getId(),
                    quiz.getQuestion()
            );
        }
    }

    // 사용자가 제출하는 답안
    public record AnswerRequest(Boolean answer) {
    }

    // 정답 확인 결과
    public record AnswerResult(
            boolean correct,
            String explanation
    ) {
    }
}