package com.ssafy.msjbe.flow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FlowAnalyzeResponse {
    private String summary;
    private String flowtype;
}
