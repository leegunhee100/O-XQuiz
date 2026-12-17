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

// 퀴즈 등록, 조회, 수정, 삭제, 랜덤 출제, 정답 확인을 담당하는 서비스입니다.
@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;

    // 문제 등록
    public QuizDto createQuiz(QuizDto dto) {

        validateContent(dto.content());

        Quiz quiz = new Quiz(
                dto.content(),
                dto.answer(),
                null
        );

        return toDto(quizRepository.save(quiz));
    }

    // 전체 문제 목록 조회
    @Transactional(readOnly = true)
    public List<QuizDto> getAllQuizzes() {

        return quizRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // 문제 하나 조회
    @Transactional(readOnly = true)
    public QuizDto getQuiz(Long id) {

        Quiz quiz = findQuiz(id);

        return toDto(quiz);
    }

    // 문제 수정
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

    // 문제 삭제
    public void deleteQuiz(Long id) {

        Quiz quiz = findQuiz(id);

        quizRepository.delete(quiz);
    }

    // 랜덤 퀴즈 출제
    // 문제가 없으면 null을 반환합니다.
    @Transactional(readOnly = true)
    public QuizDto.QuestionOnly getRandomQuiz() {

        Quiz quiz = quizRepository.findRandomQuiz()
                .orElse(null);

        // 출제할 문제가 없는 경우
        if (quiz == null) {
            return null;
        }

        // 문제 ID와 내용만 전달합니다.
        // 정답은 참여자에게 노출하지 않습니다.
        return new QuizDto.QuestionOnly(
                quiz.getId(),
                quiz.getQuestion()
        );
    }

    // 정답 확인
    @Transactional(readOnly = true)
    public QuizDto.AnswerResult checkAnswer(
            Long id,
            Boolean userAnswer
    ) {

        // 답안을 선택하지 않은 경우
        if (userAnswer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "답안을 선택해 주세요."
            );
        }

        Quiz quiz = findQuiz(id);

        // 사용자의 답과 DB에 저장된 정답 비교
        boolean correct = quiz.getAnswer().equals(userAnswer);

        return new QuizDto.AnswerResult(
                correct,
                quiz.getExplanation()
        );
    }

    // 문제 내용 검사
    private void validateContent(String content) {

        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "문제 내용을 입력해 주세요."
            );
        }
    }

    // 문제 ID로 퀴즈 찾기
    private Quiz findQuiz(Long id) {

        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "해당 퀴즈를 찾을 수 없습니다."
                ));
    }

    // Entity를 DTO로 변환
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