package com.example.oxquiz.entity;

import com.example.oxquiz.dto.QuizDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

// OX 퀴즈 문제 한 건을 DB에 저장하기 위한 엔티티입니다.
@Getter
@NoArgsConstructor
@Entity
public class Quiz extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, columnDefinition = "TEXT") //이름, 길이, NULL 허용 여부 등을 설정
    // 화면에 표시할 문제 내용입니다.
    private String content;
    @Column(nullable = false)
    // 문제의 정답입니다. true는 O, false는 X를 의미합니다.
    private boolean answer;
    @Column(nullable = false, length = 50)
    private String writer;

    // 새 퀴즈를 등록할 때 사용하는 생성자입니다.
    public Quiz(String content, boolean answer, String writer) {
        this.content = content; this.answer = answer; this.writer = writer;
    }
    // 기존 퀴즈의 내용, 정답, 작성자를 수정합니다.
    public void update(String content, boolean answer, String writer) {
        this.content = content; this.answer = answer; this.writer = writer;
    }
    // 엔티티 데이터를 화면 전달용 DTO로 변환합니다.
    public QuizDto toDto() { return new QuizDto(id, content, answer, writer, getCreatedAt(), getUpdatedAt()); }
}
