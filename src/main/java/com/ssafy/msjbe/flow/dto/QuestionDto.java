package com.ssafy.msjbe.flow.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.List;

@Getter
@NoArgsConstructor
public class QuestionDto {
    private String id;
    private String text;
    private List<String> answerOptions;
}