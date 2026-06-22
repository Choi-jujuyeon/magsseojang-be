package com.ssafy.msjbe.flow.dto;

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
    private List<SegmentDto> segments;
    private List<RelationDto> relations;
    private List<QADto> qaHistory;
    private boolean sessionComplete;
    private boolean bookmarked;
    private LocalDateTime createdAt;
}