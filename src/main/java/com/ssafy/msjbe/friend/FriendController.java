package com.ssafy.msjbe.friend;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.msjbe.common.CurrentUser;
import com.ssafy.msjbe.friend.dto.ActiveCountResponse;
import com.ssafy.msjbe.friend.dto.FriendRequestCreateRequest;
import com.ssafy.msjbe.friend.dto.FriendResponse;
import com.ssafy.msjbe.friend.dto.ReceivedRequestResponse;
import com.ssafy.msjbe.friend.service.FriendService;
import com.ssafy.msjbe.user.domain.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 친구 요청/수락/목록/삭제. 모두 토큰 주인(나) 기준.
 * 경로 규칙:
 *  - /friends/requests* : {id} 는 "친구 요청(friendship) id"
 *  - /friends/{id}      : {id} 는 "친구의 사용자 id"
 */
@Tag(name = "Friend", description = "친구 요청 / 수락 / 목록")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;
    private final CurrentUser currentUser;

    @Operation(summary = "친구 요청 보내기", description = "친구 코드로 대상을 찾아 요청(PENDING)을 만든다.")
    @PostMapping("/requests")
    public ResponseEntity<Void> createRequest(Authentication authentication,
                                              @Valid @RequestBody FriendRequestCreateRequest request) {
        User me = currentUser.get(authentication);
        friendService.createRequest(me, request.code());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "받은 친구 요청 목록", description = "내가 받은 대기중(PENDING) 요청 목록.")
    @GetMapping("/requests")
    public ResponseEntity<List<ReceivedRequestResponse>> receivedRequests(Authentication authentication) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(friendService.getReceivedRequests(meId));
    }

    @Operation(summary = "친구 요청 수락")
    @PostMapping("/requests/{id}/accept")
    public ResponseEntity<Void> accept(Authentication authentication, @PathVariable Long id) {
        Long meId = currentUser.id(authentication);
        friendService.accept(meId, id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "친구 요청 거절")
    @PostMapping("/requests/{id}/reject")
    public ResponseEntity<Void> reject(Authentication authentication, @PathVariable Long id) {
        Long meId = currentUser.id(authentication);
        friendService.reject(meId, id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "친구 목록", description = "각 친구의 활동 여부(isActive) 포함. 리포트 본문은 비공개.")
    @GetMapping
    public ResponseEntity<List<FriendResponse>> friends(Authentication authentication) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(friendService.getFriends(meId));
    }

    @Operation(summary = "지금 활동 중인 친구 수")
    @GetMapping("/active-count")
    public ResponseEntity<ActiveCountResponse> activeCount(Authentication authentication) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(new ActiveCountResponse(friendService.getActiveCount(meId)));
    }

    @Operation(summary = "친구 삭제", description = "{id} 는 친구의 사용자 id.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFriend(Authentication authentication, @PathVariable Long id) {
        Long meId = currentUser.id(authentication);
        friendService.deleteFriend(meId, id);
        return ResponseEntity.noContent().build();
    }
}
