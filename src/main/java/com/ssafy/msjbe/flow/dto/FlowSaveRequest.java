package com.ssafy.msjbe.flow.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class FlowSaveRequest {
    private String dumpText;
    private List<SegmentDto> segments;
    private List<RelationDto> relations;
    private List<QADto> qaHistory;
    private boolean sessionComplete;
}
