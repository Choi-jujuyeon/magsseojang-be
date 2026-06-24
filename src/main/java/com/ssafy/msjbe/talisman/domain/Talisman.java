package com.ssafy.msjbe.talisman.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 부적(응원) 한 행. talismans 테이블과 1:1 대응.
 * message 는 받는 사람 리포트의 AI 응원 한 줄(lucky_message) 스냅샷,
 * emotionCategory 는 받는 사람의 대표 감정 스냅샷(부적 용지 결정용)이다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Talisman {

    private Long id;
    private Long senderId;        // 보낸 사람(= 나)
    private Long receiverId;      // 받는 사람(= 친구)
    private Long recordId;        // 받는 사람의 완성된 리포트 id (중복 방지 키)
    private String message;       // 발송 시점 lucky_message 스냅샷(AI 응원 한 줄)
    private String emotionCategory; // 발송 시점 받는 사람 대표 감정 스냅샷(부적 용지 결정용)
    private String themeColor;    // 발송 시점 sender 테마색 스냅샷
    private Boolean isRead;       // 읽음 여부
    private LocalDateTime createdAt;
}
