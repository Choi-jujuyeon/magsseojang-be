package com.ssafy.msjbe.flow.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FlowQuestionResponse {
    private QuestionDto question;
    private boolean sessionComplete;
}