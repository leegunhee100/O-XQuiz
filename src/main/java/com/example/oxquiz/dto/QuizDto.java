package com.example.oxquiz.dto;
import java.time.LocalDateTime;
// 퀴즈 정보와 등록/수정 시간을 화면에 전달하는 DTO입니다.
public record QuizDto(Long id,
                      String content,
                      boolean answer,
                      String writer,
                      LocalDateTime createdAt,
                      LocalDateTime updatedAt) {

}
