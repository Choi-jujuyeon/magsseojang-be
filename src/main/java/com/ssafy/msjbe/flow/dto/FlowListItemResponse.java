package com.ssafy.msjbe.flow.dto;

import java.time.LocalDateTime;

public class FlowListItemResponse {
    private Long id;
    private String title;
    private String summary;
    private Boolean bookmarked;
    private LocalDateTime createdAt;
}
