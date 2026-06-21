package com.ssafy.msjbe.talisman.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 부적 발송 요청.
 * @param receiverId 받는 친구의 사용자 id
 * @param recordId   받는 사람의 완성된 리포트 id (같은 리포트로 중복 발송 방지 키)
 */
public record TalismanCreateRequest(

        @NotNull(message = "receiverId 는 필수입니다.")
        Long receiverId,

        @NotNull(message = "recordId 는 필수입니다.")
        Long recordId
) {
}
