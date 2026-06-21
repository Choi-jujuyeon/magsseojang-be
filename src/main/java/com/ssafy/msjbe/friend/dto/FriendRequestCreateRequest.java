package com.ssafy.msjbe.friend.dto;

import jakarta.validation.constraints.NotBlank;

/** 친구 요청 본문. 상대의 친구 코드를 담는다. 예: { "code": "MSJ-AB12CD" } */
public record FriendRequestCreateRequest(

        @NotBlank(message = "친구 코드는 필수입니다.")
        String code
) {
}
