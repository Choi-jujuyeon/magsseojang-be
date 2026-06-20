package com.ssafy.msjbe.user.dto;

import java.time.LocalDateTime;

import com.ssafy.msjbe.user.domain.User;

/**
 * 사용자 정보 응답 DTO. 중요한 원칙: password 같은 민감 정보는 절대 담지 않는다.
 * 엔티티(User)를 그대로 응답하지 않고 DTO로 변환해 노출 필드를 통제한다.
 */
public record UserResponse(
        Long id,
        String email,
        String nickname,
        String role,
        LocalDateTime createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getRole(),
                user.getCreatedAt());
    }
}
