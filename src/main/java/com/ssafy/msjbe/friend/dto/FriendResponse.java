package com.ssafy.msjbe.friend.dto;

/**
 * 친구 목록 항목. ⚠️ 리포트 본문은 절대 담지 않는다(공개 범위는 상태 메시지까지).
 *
 * @param isActive      폴링 판정 결과(마지막 활동이 2분 이내면 true)
 * @param pendingReport 이 친구가 완성했고 내가 아직 부적을 안 보낸 리포트.
 *                      Report 도메인이 아직 없어 현재는 항상 null.
 */
public record FriendResponse(
        Long id,
        String nickname,
        String statusMessage,
        String themeColor,
        String accentColor,
        boolean isActive,
        PendingReport pendingReport
) {
    /** 부적을 보낼 수 있는 "완성된 리포트" 식별자. */
    public record PendingReport(Long recordId) {
    }
}
