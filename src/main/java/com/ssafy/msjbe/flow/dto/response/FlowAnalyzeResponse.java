package com.ssafy.msjbe.flow.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.ssafy.msjbe.flow.dto.common.QuestionDto;
import com.ssafy.msjbe.flow.dto.common.RelationDto;
import com.ssafy.msjbe.flow.dto.common.SegmentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlowAnalyzeResponse {

    private List<SegmentDto> segments;
    private List<RelationDto> relations;
    private QuestionDto question;
    private boolean sessionComplete;
}
