package com.ssafy.msjbe.talisman.dto;

import java.time.LocalDateTime;

/**
 * 부적 항목(부적북 / 안 읽은 부적 공통).
 * record 라서 JSON 키가 컴포넌트명 그대로 나간다(isRead 가 "isRead" 로 직렬화됨).
 * MyBatis 매핑은 TalismanMapper.xml 의 생성자 resultMap 으로 처리한다.
 */
public record TalismanResponse(
        Long id,
        String fromNickname,     // 보낸 사람 닉네임
        String message,          // AI 응원 한 줄(lucky_message 스냅샷)
        String emotionCategory,  // 받는 사람 대표 감정(부적 용지 결정용)
        String themeColor,       // 발송 시점 sender 테마색
        LocalDateTime createdAt,
        boolean isRead
) {
}
