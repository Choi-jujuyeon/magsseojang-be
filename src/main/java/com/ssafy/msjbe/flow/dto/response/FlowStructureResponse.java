package com.ssafy.msjbe.flow.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.ssafy.msjbe.flow.dto.common.RelationDto;
import com.ssafy.msjbe.flow.dto.common.SegmentDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlowStructureResponse {

    private String title;
    private String summary;
    private String actionSuggestion;
    private String emotionCategory;

    private List<SegmentDto> segments;
    private List<RelationDto> relations;
}