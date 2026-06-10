package com.ssafy.msjbe.test;

import com.ssafy.msjbe.test.dto.TestMessageDto;
import com.ssafy.msjbe.test.service.TestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }

    @GetMapping("/api/test")
    public String test() {
        return "서버 연결 성공! 이거 지금 Vue까지 연결된거임!!";
    }

    @GetMapping("/api/test/db")
    public TestMessageDto testDb() {
        return testService.getMessage();
    }
}