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

@Service
@RequiredArgsConstructor
@Transactional

    // 퀴즈 목록/등록/수정/삭제/랜덤 출제/정답 확인을 담당합니다.

public class QuizService {

    private final QuizRepository quizRepository;

    // 문제 내용과 정답을 이용해 새 문제를 등록합니다.

    public QuizDto createQuiz(QuizDto dto) {
        validateContent(dto.content());

        Quiz quiz = new Quiz(
                dto.content(),
                dto.answer(),
                null
        );

        return toDto(quizRepository.save(quiz));
    }

    // 관리자가 전체 퀴즈 목록을 조회합니다.

    @Transactional(readOnly = true)
    public List<QuizDto> getAllQuizzes() {
        return quizRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // 관리자가 문제 ID로 특정 퀴즈를 조회합니다.

    @Transactional(readOnly = true)
    public QuizDto getQuiz(Long id) {
        Quiz quiz = findQuiz(id);
        return toDto(quiz);
    }

    // 기존 퀴즈의 내용을 수정합니다.

    public QuizDto updateQuiz(Long id, QuizDto dto) {
        validateContent(dto.content());

        Quiz quiz = findQuiz(id);

        quiz.update(
                dto.content(),
                dto.answer(),
                quiz.getExplanation()
        );

        return toDto(quiz);
    }

    // 전달받은 문제 ID에 해당하는 문제를 삭제합니다.

    public void deleteQuiz(Long id) {
        Quiz quiz = findQuiz(id);
        quizRepository.delete(quiz);
    }

    // 저장된 퀴즈 중 하나를 무작위로 출제합니다.

    @Transactional(readOnly = true)
    public QuizDto getRandomQuiz() {
        Quiz quiz = quizRepository.findRandomQuiz()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "등록된 퀴즈 문제가 없습니다."
                ));

        return toDto(quiz);
    }

    // 사용자가 선택한 답과 DB의 정답을 비교합니다.

    @Transactional(readOnly = true)
    public boolean checkAnswer(Long id, Boolean userAnswer) {
        if (userAnswer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "답안을 선택해 주세요."
            );
        }

        Quiz quiz = findQuiz(id);

        return quiz.getAnswer().equals(userAnswer);
    }

    // 문제 번호로 퀴즈를 찾습니다.

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "해당 퀴즈를 찾을 수 없습니다."
                ));
    }

    // 문제 내용이 비어 있는지 검사합니다.

    private void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "문제 내용을 입력해 주세요."
            );
        }
    }

    // 퀴즈 엔티티를 화면 전달용 DTO로 변환합니다.

    private QuizDto toDto(Quiz quiz) {
        return new QuizDto(
                quiz.getId(),
                quiz.getQuestion(),
                quiz.getAnswer(),
                null,
                quiz.getCreatedAt(),
                quiz.getUpdatedAt()
        );
    }
}