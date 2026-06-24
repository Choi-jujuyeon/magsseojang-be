package com.ssafy.msjbe.flow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowListItemResponse {
    private Long id;
    private String title;
    private String summary;
    private String emotionCategory;
    private String actionSuggestion;
    private Boolean bookmarked;
    private LocalDateTime createdAt;
    private String dominantType;
    private String coreTrigger;
    private Integer coreTriggerRatio;
    private String luckyMessage;
}