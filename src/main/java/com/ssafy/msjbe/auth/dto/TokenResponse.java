package com.ssafy.msjbe.auth.dto;

/**
 * 로그인 / 토큰 재발급 응답.
 *  - accessToken : 매 API 요청 헤더에 "Authorization: Bearer {accessToken}" 으로 실어 보낸다(짧은 수명).
 *  - refreshToken : 액세스 토큰이 만료되면 /auth/refresh 로 보내 새 토큰 쌍을 받는다(긴 수명, 안전하게 보관).
 */
public record TokenResponse(String accessToken, String refreshToken, String tokenType) {

    public static TokenResponse of(String accessToken, String refreshToken) {
        return new TokenResponse(accessToken, refreshToken, "Bearer");
    }
}
