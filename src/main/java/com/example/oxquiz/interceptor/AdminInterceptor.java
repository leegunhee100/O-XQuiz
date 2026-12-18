
package com.example.oxquiz.interceptor;

import com.example.oxquiz.dto.MemberDto;
import jakarta.servlet.http.*;
import org.springframework.web.servlet.HandlerInterceptor;

// 관리자 권한이 있는 사용자만 관리자 페이지에 접근하도록 검사하는 클래스입니다.
public class AdminInterceptor implements HandlerInterceptor {

    // 컨트롤러가 실행되기 전에 호출되는 메서드입니다.
    // true를 반환하면 요청을 계속 진행하고, false를 반환하면 요청을 중단합니다.
    @Override
    public boolean preHandle(
            HttpServletRequest req,
            HttpServletResponse res,
            Object handler
    ) throws Exception {

        // 현재 브라우저 세션에서 로그인한 회원 정보를 가져옵니다.
        MemberDto m = (MemberDto) req.getSession()
                .getAttribute("loginMember");

        // 회원 정보가 없거나 관리자 권한이 아닌 경우를 검사합니다.
        // m == null : 로그인 정보가 없는 경우
        // role().name().equals("ADMIN") == false : 관리자가 아닌 경우
        if (m == null || m.role().name().equals("ADMIN") == false) {

            // 관리자 권한이 없으므로 메인 페이지로 이동시킵니다.
            res.sendRedirect("/");

            // false를 반환하여 요청 처리를 중단합니다.
            return false;
        }

        // 관리자 권한이 확인되었으므로 요청을 계속 진행합니다.
        return true;
    }
}
