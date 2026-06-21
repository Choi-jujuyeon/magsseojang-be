package com.ssafy.msjbe.talisman.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ssafy.msjbe.friend.domain.Friendship;
import com.ssafy.msjbe.friend.mapper.FriendshipMapper;
import com.ssafy.msjbe.talisman.domain.Talisman;
import com.ssafy.msjbe.talisman.dto.TalismanCreateRequest;
import com.ssafy.msjbe.talisman.dto.TalismanResponse;
import com.ssafy.msjbe.talisman.dto.UnreadTalismanResponse;
import com.ssafy.msjbe.talisman.mapper.TalismanMapper;
import com.ssafy.msjbe.user.domain.User;

import lombok.RequiredArgsConstructor;

/**
 * 부적(응원) 발송/조회/읽음 비즈니스 로직.
 * ⚠️ 응원 문구(message) 생성은 Report 도메인(AI) 담당이라 범위 밖 → message 는 비워서(null) 발송한다.
 */
@Service
@RequiredArgsConstructor
public class TalismanService {

    private final TalismanMapper talismanMapper;
    private final FriendshipMapper friendshipMapper;

    /**
     * 부적 발송.
     *  - 받는 사람이 ACCEPTED 친구인지 검증(아니면 400)
     *  - 같은 리포트로 이미 보냈으면 409
     *  - theme_color 는 발송 시점 내 테마색 스냅샷, message 는 비움
     */
    @Transactional
    public void send(User me, TalismanCreateRequest request) {
        Friendship friendship = friendshipMapper.findBetween(me.getId(), request.receiverId());
        if (friendship == null || !"ACCEPTED".equals(friendship.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ACCEPTED 상태의 친구에게만 부적을 보낼 수 있습니다.");
        }

        if (talismanMapper.countBySenderAndRecord(me.getId(), request.recordId()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 이 리포트로 부적을 보냈습니다.");
        }

        Talisman talisman = Talisman.builder()
                .senderId(me.getId())
                .receiverId(request.receiverId())
                .recordId(request.recordId())
                .message(null)                 // 범위 밖: 응원 문구는 비워 둔다
                .themeColor(me.getThemeColor()) // 발송 시점 내 테마색 스냅샷
                .build();
        talismanMapper.insert(talisman);
    }

    /** 내가 받은 부적 전체(부적북). */
    public List<TalismanResponse> getReceived(Long meId) {
        return talismanMapper.findReceived(meId);
    }

    /** 안 읽은 부적: 개수 + 최신 목록. */
    public UnreadTalismanResponse getUnread(Long meId) {
        long count = talismanMapper.countUnread(meId);
        List<TalismanResponse> items = talismanMapper.findUnread(meId);
        return new UnreadTalismanResponse(count, items);
    }

    /** 읽음 처리. 받는 사람 본인만 가능. 없으면 404, 남의 것이면 403. */
    @Transactional
    public void markAsRead(Long meId, Long talismanId) {
        Talisman talisman = talismanMapper.findById(talismanId);
        if (talisman == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "부적을 찾을 수 없습니다.");
        }
        if (!talisman.getReceiverId().equals(meId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "내가 받은 부적만 읽음 처리할 수 있습니다.");
        }
        talismanMapper.markAsRead(talismanId);
    }
}
