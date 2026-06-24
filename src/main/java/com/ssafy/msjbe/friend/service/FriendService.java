package com.ssafy.msjbe.friend.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ssafy.msjbe.flow.mapper.FlowMapper;
import com.ssafy.msjbe.friend.domain.Friendship;
import com.ssafy.msjbe.friend.dto.FriendResponse;
import com.ssafy.msjbe.friend.dto.ReceivedRequestResponse;
import com.ssafy.msjbe.friend.mapper.FriendshipMapper;
import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 친구 요청/수락/목록/삭제 + 활동 중 인원수 비즈니스 로직.
 */
@Service
@RequiredArgsConstructor
public class FriendService {

    /** 활동 중(🟢) 판정 기준: 마지막 활동이 2분(120초) 이내. 이 규칙은 여기 한 곳에만 둔다. */
    private static final long ACTIVE_THRESHOLD_SECONDS = 120;

    private final FriendshipMapper friendshipMapper;
    private final UserMapper userMapper;
    private final FlowMapper flowMapper;

    /**
     * 친구 요청 생성(요청 → 수락 방식).
     *  - 코드로 대상 조회, 없으면 404
     *  - 자기 자신 / 이미 친구 / 이미 요청중 이면 409
     *  - 과거 거절됐던 사이면 내 방향의 새 요청으로 되살린다
     */
    @Transactional
    public void createRequest(User me, String code) {
        User target = userMapper.findByFriendCode(code);
        if (target == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 친구 코드의 사용자를 찾을 수 없습니다.");
        }
        if (target.getId().equals(me.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "자기 자신에게는 친구 요청을 보낼 수 없습니다.");
        }

        Friendship existing = friendshipMapper.findBetween(me.getId(), target.getId());
        if (existing != null) {
            switch (existing.getStatus()) {
                case "ACCEPTED" -> throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 친구입니다.");
                case "PENDING"  -> throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리 대기중인 요청이 있습니다.");
                // 과거에 거절된 관계라면 같은 행을 내 방향의 새 요청으로 재사용(unique 제약 회피).
                default -> friendshipMapper.reactivateRequest(existing.getId(), me.getId(), target.getId());
            }
            return;
        }

        Friendship request = Friendship.builder()
                .requesterId(me.getId())
                .addresseeId(target.getId())
                .status("PENDING")
                .build();
        friendshipMapper.insertRequest(request);
    }

    /** 내가 받은 대기중(PENDING) 요청 목록. */
    public List<ReceivedRequestResponse> getReceivedRequests(Long meId) {
        return friendshipMapper.findReceivedPending(meId);
    }

    /** 요청 수락. 본인이 addressee 이고 상태가 PENDING 일 때만. */
    @Transactional
    public void accept(Long meId, Long requestId) {
        Friendship request = loadPendingForAddressee(meId, requestId);
        friendshipMapper.updateStatus(request.getId(), "ACCEPTED", LocalDateTime.now());
    }

    /** 요청 거절. 본인이 addressee 이고 상태가 PENDING 일 때만. */
    @Transactional
    public void reject(Long meId, Long requestId) {
        Friendship request = loadPendingForAddressee(meId, requestId);
        friendshipMapper.updateStatus(request.getId(), "REJECTED", null);
    }

    /**
     * 친구 목록(각 친구의 활동 여부 포함).
     * pendingReport 는 "부적 아이콘 노출 조건": 그 친구가 오늘 새로쓰기를 완성했고,
     * 내가 아직 그 리포트로 부적을 보내지 않았을 때만 채운다(없으면 null → 아이콘 숨김).
     */
    public List<FriendResponse> getFriends(Long meId) {
        LocalDateTime now = LocalDateTime.now();
        return friendshipMapper.findFriends(meId).stream()
                .map(friend -> {
                    Long pendingRecordId = flowMapper.findTodayPendingReportId(friend.getId(), meId);
                    return new FriendResponse(
                            friend.getId(),
                            friend.getNickname(),
                            friend.getStatusMessage(),
                            friend.getThemeColor(),
                            friend.getAccentColor(),
                            isActive(friend.getLastActiveAt(), now),
                            pendingRecordId == null
                                    ? null
                                    : new FriendResponse.PendingReport(pendingRecordId)
                    );
                })
                .toList();
    }

    /** 지금 활동 중인 친구 수. 친구 목록의 isActive 판정을 그대로 재사용(규칙 단일화). */
    public long getActiveCount(Long meId) {
        return getFriends(meId).stream().filter(FriendResponse::isActive).count();
    }

    /** 친구 삭제. {friendUserId} 는 친구의 사용자 id. ACCEPTED 관계가 없으면 404. */
    @Transactional
    public void deleteFriend(Long meId, Long friendUserId) {
        Friendship friendship = friendshipMapper.findBetween(meId, friendUserId);
        if (friendship == null || !"ACCEPTED".equals(friendship.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "친구 관계를 찾을 수 없습니다.");
        }
        friendshipMapper.deleteById(friendship.getId());
    }

    /** 수락/거절 공통: 요청 존재(404) + 내가 addressee(403) + PENDING 상태(409) 검증. */
    private Friendship loadPendingForAddressee(Long meId, Long requestId) {
        Friendship request = friendshipMapper.findById(requestId);
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "친구 요청을 찾을 수 없습니다.");
        }
        if (!request.getAddresseeId().equals(meId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "내가 받은 요청만 처리할 수 있습니다.");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리된 요청입니다.");
        }
        return request;
    }

    private boolean isActive(LocalDateTime lastActiveAt, LocalDateTime now) {
        if (lastActiveAt == null) {
            return false;
        }
        return Duration.between(lastActiveAt, now).getSeconds() < ACTIVE_THRESHOLD_SECONDS;
    }
}
