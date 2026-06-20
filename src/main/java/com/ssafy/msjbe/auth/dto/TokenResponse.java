package com.ssafy.msjbe.auth.dto;

/**
 * 로그인 응답. 클라이언트는 accessToken을 저장해두고
 * 이후 요청 헤더에 "Authorization: Bearer {accessToken}" 형태로 실어 보낸다.
 */
public record TokenResponse(String accessToken, String tokenType) {

    public static TokenResponse bearer(String accessToken) {
        return new TokenResponse(accessToken, "Bearer");
    }
}
