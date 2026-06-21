package com.ssafy.msjbe.presence.dto;

import java.time.LocalDateTime;

/** heartbeat 응답. 갱신된 마지막 활동 시각을 돌려준다. */
public record HeartbeatResponse(LocalDateTime lastActiveAt) {
}
