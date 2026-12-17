package com.example.oxquiz.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Quiz extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String question;

    @Column(nullable = false)
    private Boolean answer;

    @Column(length = 1000)
    private String explanation;

    public Quiz(String question, Boolean answer, String explanation) {
        this.question = question;
        this.answer = answer;
        this.explanation = explanation;
    }

    public void update(String question, Boolean answer, String explanation) {
        this.question = question;
        this.answer = answer;
        this.explanation = explanation;
    }
}