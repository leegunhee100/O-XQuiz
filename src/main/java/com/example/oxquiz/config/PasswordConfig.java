package com.example.oxquiz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// 스프링 프로젝트에서 사용할 보안 관련 설정을 모아 두는 클래스입니다.
@Configuration
public class PasswordConfig {

    // @Bean을 붙이면 이 메서드가 반환하는 객체를 스프링 컨테이너에 등록합니다.
    // 다른 클래스에서 PasswordEncoder 타입으로 주입받아 사용할 수 있습니다.
    @Bean
    public PasswordEncoder passwordEncoder() {

        // BCrypt 방식으로 비밀번호를 암호화하고 비교하는 객체를 생성합니다.
        // 회원가입이나 비밀번호 변경 시 평문 비밀번호 대신 암호화된 값을 저장하도록 합니다.
        // 로그인할 때도 입력한 비밀번호가 저장된 암호화 값과 일치하는지 검사할 때 사용합니다.
        return new BCryptPasswordEncoder();
    }
}
