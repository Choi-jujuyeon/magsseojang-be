package com.ssafy.msjbe.flow.dto.response;

import com.ssafy.msjbe.flow.dto.common.QuestionDto;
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