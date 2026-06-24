package com.ssafy.msjbe.flow.dto.response;

import com.ssafy.msjbe.flow.dto.common.QADto;
import com.ssafy.msjbe.flow.dto.common.RelationDto;
import com.ssafy.msjbe.flow.dto.common.SegmentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FlowDetailResponse {
    private Long id;
    private String dumpText;
    private String title;
    private String summary;
    private String emotionCategory;
    private String actionSuggestion;
    private List<SegmentDto> segments;
    private List<RelationDto> relations;
    private List<QADto> qaHistory;
    private boolean sessionComplete;
    private Boolean bookmarked;
    private LocalDateTime createdAt;
    private String coreTrigger;
    private Integer coreTriggerRatio;
    private String luckyMessage;
}