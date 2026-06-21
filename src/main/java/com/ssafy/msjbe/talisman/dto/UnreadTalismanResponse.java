package com.ssafy.msjbe.talisman.dto;

import java.util.List;

/** 안 읽은 부적 알림용. 개수 + 최신순 목록. */
public record UnreadTalismanResponse(
        long count,
        List<TalismanResponse> items
) {
}
