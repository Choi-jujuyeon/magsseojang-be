package com.ssafy.msjbe.flow.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Flow {
    private Long id;
    private Long userId;
    private String dumpText;

    private String title;
    private String summary;
    private String emotionCategory;
    private String actionSuggestion;

    private String coreTrigger;
    private Integer coreTriggerRatio;
    private String luckyMessage;
    private String oneLine;

    private String segmentsJson;
    private String relationsJson;
    private String qaJson;

    private boolean sessionComplete;
    private Boolean bookmarked;
    private LocalDateTime createdAt;

}