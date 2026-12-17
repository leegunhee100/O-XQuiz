package com.example.oxquiz.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 브라우저의 요청을 받아 화면을 연결하는 컨트롤러입니다.
@Controller
public class HomeController {

    // 사이트의 기본 주소("/")로 GET 요청이 들어오면 실행됩니다.
    @GetMapping("/")
    public String home() {

        // templates 폴더에 있는 index.html 화면을 사용자에게 보여 줍니다.
        // 문자열은 HTML 파일의 경로를 의미하며, 보통 확장자는 생략합니다.
        return "index";
    }
}
