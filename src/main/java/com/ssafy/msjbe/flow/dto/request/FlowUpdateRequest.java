package com.ssafy.msjbe.flow.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FlowUpdateRequest {
    private String title;
    private Boolean bookmarked;
    private String oneLine;
}
