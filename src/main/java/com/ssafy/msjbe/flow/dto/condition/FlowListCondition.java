package com.ssafy.msjbe.flow.dto.condition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowListCondition {

    private Long userId;
    private String keyword;
    private Boolean bookmarked;
    private int offset;
    private int size;
    private String emotionCategory;
}