package com.example.oxquiz.config;

import com.example.oxquiz.interceptor.*;
import com.example.oxquiz.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 웹 요청이 컨트롤러에 도착하기 전에 실행할 인터셉터를 등록하는 설정 클래스입니다.
@Configuration
// final 필드인 MemberService를 생성자에 자동으로 넣어 줍니다.
@RequiredArgsConstructor
// WebMvcConfigurer를 구현하면 Spring MVC의 웹 설정을 직접 추가할 수 있습니다.
public class WebConfig implements WebMvcConfigurer {

    // 가입 승인 여부를 확인하는 ApprovalInterceptor에 전달할 회원 서비스입니다.
    private final MemberService memberService;

    // 애플리케이션에서 사용할 인터셉터와 적용할 URL 경로를 등록합니다.
    // InterceptorRegistry는 인터셉터 등록 정보를 관리하는 객체입니다.
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // 1. 로그인 여부 검사
        // 마이페이지, 비밀번호 변경, 퀴즈, 관리자 페이지에 접근할 때 로그인 여부를 확인합니다.
        // 로그인하지 않은 사용자가 해당 경로에 접근하면 LoginInterceptor가 요청을 차단하거나
        // 로그인 화면으로 이동시키도록 처리합니다.
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns(
                        "/member/my-page",
                        "/member/password",
                        "/quiz/**",
                        "/admin/**"
                );

        // 2. 관리자 권한 검사
        // /admin 아래의 모든 주소에 접근할 때 관리자 권한이 있는지 확인합니다.
        // 일반 회원이 관리자 페이지에 접근하지 못하도록 보호합니다.
        registry.addInterceptor(new AdminInterceptor())
                .addPathPatterns("/admin/**");

        // 3. 회원 가입 승인 여부 검사
        // /quiz 아래의 모든 주소에 접근할 때 관리자의 가입 승인을 받았는지 확인합니다.
        // 로그인은 했지만 아직 승인되지 않은 회원이 퀴즈 기능을 사용하는 것을 막습니다.
        // MemberService를 전달하여 회원의 승인 상태를 조회할 수 있게 합니다.
        registry.addInterceptor(new ApprovalInterceptor(memberService))
                .addPathPatterns("/quiz/**");
    }
}
