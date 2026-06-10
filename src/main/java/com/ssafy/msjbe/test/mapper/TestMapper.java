package com.ssafy.msjbe.test.mapper;

import com.ssafy.msjbe.test.dto.TestMessageDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TestMapper {

    TestMessageDto findMessage();
}