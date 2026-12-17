package com.example.oxquiz.entity;

import com.example.oxquiz.dto.QuizDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

// OX 퀴즈 문제 한 건을 DB에 저장하기 위한 엔티티입니다.
@Entity
@Getter
@NoArgsConstructor
public class Quiz extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 화면에 표시할 문제 내용입니다.
    @Column(nullable = false)
    private String question;

    // 문제의 정답입니다. true는 O, false는 X를 의미합니다.
    @Column(nullable = false)
    private Boolean answer;

    // 문제 작성자입니다.
    private String writer;

    // 정답 해설입니다.
    @Column(length = 1000)
    private String explanation;

    // 새 퀴즈를 등록할 때 사용하는 생성자입니다.
    public Quiz(String question, Boolean answer, String writer, String explanation) {
        this.question = question;
        this.answer = answer;
        this.writer = writer;
        this.explanation = explanation;
    }

    // 기존 퀴즈의 내용, 정답, 작성자를 수정합니다.
    public void update(String question, Boolean answer, String writer) {
        this.question = question;
        this.answer = answer;
        this.writer = writer;
    }

    // 엔티티 데이터를 화면 전달용 DTO로 변환합니다.
    public QuizDto toDto() {
        return new QuizDto(
                id,
                question,
                answer,
                writer,
                getCreatedAt(),
                getUpdatedAt()
        );
    }
}