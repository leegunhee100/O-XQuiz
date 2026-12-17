
package com.example.oxquiz.interceptor;

import jakarta.servlet.http.*;
import org.springframework.web.servlet.HandlerInterceptor;

// 로그인이 필요한 페이지에 접근할 때 로그인 여부를 확인하는 클래스입니다.
public class LoginInterceptor implements HandlerInterceptor {

    // 컨트롤러가 실행되기 전에 로그인 여부를 검사합니다.
    @Override
    public boolean preHandle(
            HttpServletRequest req,
            HttpServletResponse res,
            Object handler
    ) throws Exception {

        // 현재 브라우저의 세션에서 로그인 회원 정보를 가져옵니다.
        // loginMember라는 이름으로 저장된 정보가 로그인 여부를 판단하는 기준입니다.
        if (req.getSession().getAttribute("loginMember") == null) {

            // 로그인 정보가 없으면 로그인 페이지로 이동시킵니다.
            res.sendRedirect("/member/login");

            // false를 반환하여 현재 요청을 중단합니다.
            return false;
        }

        // 로그인 정보가 존재하면 요청을 계속 진행합니다.
        return true;
    }
}
