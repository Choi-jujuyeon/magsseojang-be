package com.ssafy.msjbe.flow.dto.request;

import com.ssafy.msjbe.flow.dto.common.QADto;
import com.ssafy.msjbe.flow.dto.common.RelationDto;
import com.ssafy.msjbe.flow.dto.common.SegmentDto;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class FlowSaveRequest {
    private String dumpText;
    private String title;
    private String summary;
    private String emotionCategory;
    private String actionSuggestion;
    private List<SegmentDto> segments;
    private List<RelationDto> relations;
    private List<QADto> qaHistory;
    private boolean sessionComplete;
    private String coreTrigger;
    private Integer coreTriggerRatio;
    private String luckyMessage;

}
