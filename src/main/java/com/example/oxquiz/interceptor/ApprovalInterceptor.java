
package com.example.oxquiz.interceptor;

import com.example.oxquiz.dto.MemberDto;
import com.example.oxquiz.service.MemberService;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.HandlerInterceptor;

// 관리자의 회원 가입 승인 여부를 확인하는 인터셉터입니다.
@RequiredArgsConstructor
public class ApprovalInterceptor implements HandlerInterceptor {

    // 회원의 최신 승인 상태를 조회하기 위한 서비스입니다.
    // Lombok의 @RequiredArgsConstructor가 생성자를 자동으로 만들어 줍니다.
    private final MemberService memberService;

    // 컨트롤러 실행 전에 회원의 승인 상태를 검사합니다.
    @Override
    public boolean preHandle(
            HttpServletRequest req,
            HttpServletResponse res,
            Object handler
    ) throws Exception {

        // 현재 세션에서 로그인한 회원 정보를 가져옵니다.
        MemberDto m = (MemberDto) req.getSession()
                .getAttribute("loginMember");

        // 로그인한 회원이 존재하고 관리자 계정이 아닌 경우에만 검사합니다.
        if (m != null && !m.role().name().equals("ADMIN")) {

            // 세션에 저장된 정보가 오래되었을 수 있으므로
            // DB에서 해당 회원의 최신 정보를 다시 조회합니다.
            MemberDto fresh = memberService.getMember(m.id());

            // 회원의 가입 상태가 PENDING(승인 대기)인지 확인합니다.
            if (fresh.status().name().equals("PENDING")) {

                // 아직 승인을 받지 못했으므로 마이페이지로 이동시킵니다.
                res.sendRedirect("/member/my-page");

                // false를 반환하여 퀴즈 페이지 접근을 중단합니다.
                return false;
            }
        }

        // 관리자는 승인 여부를 검사하지 않고 통과합니다.
        // 승인 완료된 일반 회원도 정상적으로 통과합니다.
        return true;
    }
}
