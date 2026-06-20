package com.ssafy.msjbe.flow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowQuestionResponse {

    private QuestionDto question;
    private boolean sessionComplete;
}