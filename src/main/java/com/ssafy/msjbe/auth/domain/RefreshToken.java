package com.ssafy.msjbe.auth.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 저장된 리프레시 토큰 한 건. refresh_tokens 테이블 한 행과 1:1로 대응한다.
 *
 * - 로그인 시 발급해 INSERT 하고,
 * - /auth/refresh 에서 회전(rotation)하며 옛 행을 DELETE,
 * - /auth/logout 또는 재사용 감지 시 행을 DELETE 해 서버에서 강제 무효화한다.
 *
 * 즉, "DB에 행이 존재한다 = 아직 살아있는 리프레시 토큰"이 진실의 원천이다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    private Long id;
    private Long userId;          // 토큰 소유자(users.id)
    private String token;         // 발급된 리프레시 JWT 원문
    private LocalDateTime expiresAt; // 만료 시각(정리/검증용)
    private LocalDateTime createdAt;
}
