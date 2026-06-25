package com.ssafy.msjbe.talisman.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.ssafy.msjbe.flow.domain.Flow;
import com.ssafy.msjbe.flow.mapper.FlowMapper;

import com.ssafy.msjbe.friend.domain.Friendship;
import com.ssafy.msjbe.friend.mapper.FriendshipMapper;
import com.ssafy.msjbe.talisman.domain.Talisman;
import com.ssafy.msjbe.talisman.dto.ReceivedTalismanGroupResponse;
import com.ssafy.msjbe.talisman.dto.TalismanCreateRequest;
import com.ssafy.msjbe.talisman.dto.TalismanResponse;
import com.ssafy.msjbe.talisman.dto.UnreadTalismanResponse;
import com.ssafy.msjbe.talisman.mapper.TalismanMapper;
import com.ssafy.msjbe.user.domain.User;


import lombok.RequiredArgsConstructor;

/**
 * 부적(응원) 발송/조회/읽음 비즈니스 로직.
 * 응원 문구(message)는 기록 분석 시 생성된 luckyMessage를 사용한다.
 */
@Service
@RequiredArgsConstructor
public class TalismanService {

    private final TalismanMapper talismanMapper;
    private final FriendshipMapper friendshipMapper;
    private final FlowMapper flowMapper;
    /**
     * 부적 발송. 보내는 친구는 받는 사람의 고민 내용을 전혀 보지 못한다(요청엔 receiverId, recordId 뿐).
     *  - 받는 사람이 ACCEPTED 친구인지 검증(아니면 400)
     *  - 받는 사람이 "오늘" 완성한 리포트인지 검증(아니면 400) → 당일 새로쓰기에만 아이콘이 켜지는 규칙
     *  - 같은 리포트로 이미 보냈으면 409(여러 친구는 각자 1번씩 보낼 수 있음)
     *  - message      : 받는 사람 리포트의 AI 응원 한 줄(lucky_message) 스냅샷
     *  - emotionCategory : 받는 사람 대표 감정 스냅샷(부적 용지 종류 결정용)
     *  - themeColor   : 발송 시점 내 테마색 스냅샷
     */
    @Transactional
    public void send(User me, TalismanCreateRequest request) {
        Friendship friendship = friendshipMapper.findBetween(me.getId(), request.receiverId());

        if (friendship == null || !"ACCEPTED".equals(friendship.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ACCEPTED 상태의 친구에게만 부적을 보낼 수 있습니다."
            );
        }

        Flow flow = flowMapper.findById(request.recordId());

        if (flow == null || !flow.getUserId().equals(request.receiverId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "받는 사람의 기록만 부적으로 보낼 수 있습니다."
            );
        }

        boolean completedToday = flow.isSessionComplete()
                && flow.getCreatedAt() != null
                && flow.getCreatedAt().toLocalDate().equals(LocalDate.now());

        if (!completedToday) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "오늘 작성된 완성 기록에만 부적을 보낼 수 있습니다."
            );
        }

        if (talismanMapper.countBySenderAndRecord(me.getId(), request.recordId()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 이 리포트로 부적을 보냈습니다."
            );
        }

        String message = flow.getLuckyMessage() == null || flow.getLuckyMessage().isBlank()
                ? "오늘의 마음을 잘 기록한 것만으로도 충분히 의미 있어요."
                : flow.getLuckyMessage();

        Talisman talisman = Talisman.builder()
                .senderId(me.getId())
                .receiverId(request.receiverId())
                .recordId(request.recordId())
                .message(message)
                .emotionCategory(flow.getEmotionCategory())
                .themeColor(me.getThemeColor())
                .build();
        talismanMapper.insert(talisman);
    }

    /**
     * 부적북(받은 부적). "하루에 1개"로 묶어서 반환한다.
     * 같은 날 여러 친구가 보냈어도 한 칸으로 합치고, 대표 닉네임 + 보낸 친구 수를 담는다.
     * (알림은 따로 getUnread 로 매 발송마다 계속 뜨게 한다.)
     */
    public List<ReceivedTalismanGroupResponse> getReceivedGrouped(Long meId) {
        List<TalismanResponse> received = talismanMapper.findReceived(meId); // 최신순(created_at DESC)

        // 날짜별로 묶는다. 소스가 최신순이라 각 그룹의 첫 항목이 그 날 "가장 최근" 부적이다.
        Map<LocalDate, List<TalismanResponse>> byDay = new LinkedHashMap<>();
        for (TalismanResponse t : received) {
            LocalDate day = t.createdAt().toLocalDate();
            byDay.computeIfAbsent(day, d -> new ArrayList<>()).add(t);
        }

        List<ReceivedTalismanGroupResponse> result = new ArrayList<>();
        for (Map.Entry<LocalDate, List<TalismanResponse>> entry : byDay.entrySet()) {
            List<TalismanResponse> items = entry.getValue();
            TalismanResponse latest = items.get(0); // 그 날 가장 최근 발송

            // 닉네임 기준 중복 제거 후 보낸 사람 목록 생성(최신순 유지)
            Set<String> seen = new LinkedHashSet<>();
            List<ReceivedTalismanGroupResponse.SenderInfo> senders = new ArrayList<>();
            for (TalismanResponse t : items) {
                if (seen.add(t.fromNickname())) {
                    senders.add(new ReceivedTalismanGroupResponse.SenderInfo(t.fromNickname(), t.themeColor()));
                }
            }

            int senderCount = senders.size();

            boolean allRead = items.stream().allMatch(TalismanResponse::isRead);

            result.add(new ReceivedTalismanGroupResponse(
                    entry.getKey(),
                    latest.fromNickname(),
                    senderCount,
                    senders,
                    latest.message(),
                    latest.emotionCategory(),
                    latest.createdAt(),
                    allRead
            ));
        }

        return result;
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

    /**
     * 부적북 한 칸(하루치) 읽음 처리. 그 날 받은 부적을 한꺼번에 읽음으로 바꾼다.
     * 본인이 받은 부적만 대상이므로 별도 소유권 검증 없이 receiver_id 조건으로 안전하다.
     */
    @Transactional
    public void markDayAsRead(Long meId, LocalDate date) {
        talismanMapper.markReceivedDayAsRead(meId, date);
    }
}
