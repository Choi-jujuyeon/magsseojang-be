package com.ssafy.msjbe.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 토큰 재발급(/auth/refresh) 및 로그아웃(/auth/logout) 공통 요청 본문.
 * 로그인 시 발급받은 refreshToken을 담는다. 예: { "refreshToken": "eyJhbGci..." }
 */
public record RefreshRequest(

        @NotBlank(message = "refreshToken 은 필수입니다.")
        String refreshToken
) {
}
