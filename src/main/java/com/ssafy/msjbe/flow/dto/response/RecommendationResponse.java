package com.ssafy.msjbe.flow.dto.response;

import java.util.List;

public record RecommendationResponse(List<RecommendationItemDto> recommendations) {
}
