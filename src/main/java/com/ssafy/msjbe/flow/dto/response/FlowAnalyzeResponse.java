package com.ssafy.msjbe.flow.dto.response;

import com.ssafy.msjbe.flow.dto.common.QuestionDto;
import com.ssafy.msjbe.flow.dto.common.RelationDto;
import com.ssafy.msjbe.flow.dto.common.SegmentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowAnalyzeResponse {

    private String title;
    private String summary;
    private String actionSuggestion;
    private String emotionCategory;

    private String coreTrigger;
    private Integer coreTriggerRatio;
    private String luckyMessage;

    private List<SegmentDto> segments;
    private List<RelationDto> relations;
    private QuestionDto question;
    private boolean sessionComplete;
    private Integer totalQuestions;

}