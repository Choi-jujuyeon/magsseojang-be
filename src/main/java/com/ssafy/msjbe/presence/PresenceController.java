package com.ssafy.msjbe.presence;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.msjbe.common.CurrentUser;
import com.ssafy.msjbe.presence.dto.HeartbeatResponse;
import com.ssafy.msjbe.presence.service.PresenceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * 활동 상태(폴링). 실시간(WebSocket/SSE) 대신 heartbeat 로 처리한다.
 */
@Tag(name = "Presence", description = "활동 상태(heartbeat)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/presence")
@RequiredArgsConstructor
public class PresenceController {

    private final PresenceService presenceService;
    private final CurrentUser currentUser;

    @Operation(summary = "heartbeat", description = "내 마지막 활동 시각을 현재로 갱신한다(30초마다 호출).")
    @PostMapping("/heartbeat")
    public ResponseEntity<HeartbeatResponse> heartbeat(Authentication authentication) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(new HeartbeatResponse(presenceService.heartbeat(meId)));
    }
}
