package com.example.oxquiz.repository;

import com.example.oxquiz.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

    // 퀴즈 데이터를 DB에서 처리하는 저장소입니다.
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    // DB에서 퀴즈 한 건을 무작위로 선택합니다.
    @Query(value = "SELECT * FROM quiz ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Optional<Quiz> findRandomQuiz();

}