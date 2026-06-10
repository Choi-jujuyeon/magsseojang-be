package com.ssafy.msjbe.test.service;

import com.ssafy.msjbe.test.dto.TestMessageDto;
import com.ssafy.msjbe.test.mapper.TestMapper;
import org.springframework.stereotype.Service;

@Service
public class TestService {

    private final TestMapper testMapper;

    public TestService(TestMapper testMapper) {
        this.testMapper = testMapper;
    }

    public TestMessageDto getMessage() {
        return testMapper.findMessage();
    }
}