package com.ssafy.msjbe.friend.dto;

/** "지금 활동 중 N명" 응답. 예: { "count": 3 } */
public record ActiveCountResponse(long count) {
}
