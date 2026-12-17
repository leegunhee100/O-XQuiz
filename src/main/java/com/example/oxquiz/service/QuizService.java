package com.example.oxquiz.service;

import com.example.oxquiz.dto.QuizDto;
import com.example.oxquiz.entity.Quiz;
import com.example.oxquiz.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;

    // 문제 등록
    public QuizDto createQuiz(QuizDto dto) {
        Quiz quiz = new Quiz(
                dto.question(),
                dto.answer(),
                dto.explanation()
        );

        return QuizDto.from(quizRepository.save(quiz));
    }

    // 전체 문제 목록 조회
    @Transactional(readOnly = true)
    public List<QuizDto> getAllQuizzes() {
        return quizRepository.findAll()
                .stream()
                .map(QuizDto::from)
                .toList();
    }

    // 문제 하나 조회
    @Transactional(readOnly = true)
    public QuizDto getQuiz(Long id) {
        Quiz quiz = findQuiz(id);
        return QuizDto.from(quiz);
    }

    // 문제 수정
    public QuizDto updateQuiz(Long id, QuizDto dto) {
        Quiz quiz = findQuiz(id);

        quiz.update(
                dto.question(),
                dto.answer(),
                dto.explanation()
        );

        return QuizDto.from(quiz);
    }

    // 문제 삭제
    public void deleteQuiz(Long id) {
        Quiz quiz = findQuiz(id);
        quizRepository.delete(quiz);
    }

    // 랜덤 퀴즈 출제
    @Transactional(readOnly = true)
    public QuizDto.QuestionOnly getRandomQuiz() {
        List<Quiz> quizzes = quizRepository.findAll();

        if (quizzes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "등록된 퀴즈 문제가 없습니다."
            );
        }

        int randomIndex = ThreadLocalRandom.current()
                .nextInt(quizzes.size());

        return QuizDto.QuestionOnly.from(quizzes.get(randomIndex));
    }

    // 정답 확인
    @Transactional(readOnly = true)
    public QuizDto.AnswerResult checkAnswer(
            Long id,
            Boolean userAnswer
    ) {
        if (userAnswer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "답안을 선택해 주세요."
            );
        }

        Quiz quiz = findQuiz(id);

        boolean correct = quiz.getAnswer().equals(userAnswer);

        return new QuizDto.AnswerResult(
                correct,
                quiz.getExplanation()
        );
    }

    // 문제 번호로 퀴즈 찾기
    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "해당 퀴즈를 찾을 수 없습니다."
                ));
    }
}