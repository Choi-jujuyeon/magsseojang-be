package com.ssafy.msjbe.talisman.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 부적(응원) 한 행. talismans 테이블과 1:1 대응.
 * ⚠️ message(응원 문구) 생성은 Report 도메인 담당이라 이번 범위 밖 → 현재는 NULL 로 둔다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Talisman {

    private Long id;
    private Long senderId;     // 보낸 사람(= 나)
    private Long receiverId;   // 받는 사람(= 친구)
    private Long recordId;     // 받는 사람의 완성된 리포트 id (중복 방지 키)
    private String message;    // 자동 생성 응원 문구(현재 범위 밖, NULL)
    private String themeColor; // 발송 시점 sender 테마색 스냅샷
    private Boolean isRead;    // 읽음 여부
    private LocalDateTime createdAt;
}
