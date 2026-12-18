package com.example.oxquiz.service;
import com.example.oxquiz.dto.QuizDto;
import com.example.oxquiz.entity.Quiz;
import com.example.oxquiz.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
// 퀴즈 목록/등록/수정/삭제/랜덤 출제/정답 확인을 담당합니다.
@Service @RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepository;
    // 전체 퀴즈를 조회하고 화면 전달용 DTO 목록으로 변환합니다.
    @Transactional(readOnly = true) public List<QuizDto> list() {
        return quizRepository.findAll().stream().map(Quiz::toDto).toList();
    }
    // 문제 내용과 작성자를 검사한 후 새 문제를 DB에 저장합니다.
    @Transactional public void insert(String content, boolean answer, String writer) {
        validate(content, writer); quizRepository.save(new Quiz(content.trim(), answer, writer.trim()));
    }
    @Transactional(readOnly = true) public QuizDto get(Long id) {
        return quizRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("문제를 찾을 수 없습니다.")).toDto();
    }
    // 문제 ID로 기존 문제를 찾고 입력된 내용으로 수정합니다.
    @Transactional public void update(Long id, String content, boolean answer, String writer) {
        validate(content, writer);
        Quiz q=quizRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("문제를 찾을 수 없습니다."));
        q.update(content.trim(), answer, writer.trim());
    }
    // 전달받은 문제 ID에 해당하는 문제를 삭제합니다.
    @Transactional public void delete(Long id) {
        quizRepository.deleteById(id);
    }
    // 저장된 문제 중 하나를 무작위로 가져옵니다.
    @Transactional(readOnly = true) public QuizDto random() {
        return quizRepository.findRandomQuiz().map(Quiz::toDto).orElse(null);
    }
    // 사용자가 선택한 답과 DB의 정답을 비교합니다.
    @Transactional(readOnly = true) public boolean check(Long id, boolean answer) {
        Quiz q=quizRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("문제를 찾을 수 없습니다."));
        return q.isAnswer()==answer;
    }
    // 문제 내용과 작성자가 비어 있는지 검사하는 공통 검증 메서드입니다.
    private void validate(String content, String writer) {
        if(content==null || content.isBlank()) throw new IllegalArgumentException("문제 내용을 입력하세요.");
        if(writer==null || writer.isBlank()) throw new IllegalArgumentException("작성자를 입력하세요.");
    }
}
