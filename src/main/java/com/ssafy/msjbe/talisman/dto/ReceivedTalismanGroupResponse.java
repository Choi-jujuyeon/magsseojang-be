package com.ssafy.msjbe.talisman.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 부적북(받은 부적) 한 칸. "하루에 1개"로 묶은 결과.
 * 여러 친구가 같은 날 보냈어도 한 칸으로 합쳐서 보여준다.
 *
 * 표시 규칙(프론트):
 *  - senderCount == 1  → "{representativeNickname}님이 부적을 보냈어요"
 *  - senderCount  > 1  → "{representativeNickname} 외 {senderCount - 1}명이 부적을 보냈어요"
 *
 * @param date                   받은 날짜(이 날짜 단위로 1칸)
 * @param representativeNickname 가장 최근에 보낸 친구 닉네임(대표 표시용)
 * @param senderCount            그 날 부적을 보낸 친구 수(총합)
 * @param senders                그 날 보낸 친구 목록(드롭다운용). 최신순.
 * @param message                AI 응원 한 줄(받는 사람 리포트의 lucky_message). 받는 사람만 본다.
 * @param emotionCategory        받는 사람 대표 감정. 부적 "용지 종류"를 이 값으로 고른다.
 * @param latestCreatedAt        그 날 가장 최근 발송 시각(정렬용)
 * @param read                   그 날 받은 부적을 모두 읽었는지 여부
 */
public record ReceivedTalismanGroupResponse(
        LocalDate date,
        String representativeNickname,
        int senderCount,
        List<SenderInfo> senders,
        String message,
        String emotionCategory,
        LocalDateTime latestCreatedAt,
        boolean read
) {
    /** 드롭다운에 표시할 보낸 사람 정보. */
    public record SenderInfo(String nickname, String themeColor) {}
}
