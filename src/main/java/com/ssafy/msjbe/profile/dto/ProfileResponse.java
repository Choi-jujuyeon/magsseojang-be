package com.ssafy.msjbe.profile.dto;

import com.ssafy.msjbe.user.domain.User;

/** 프로필 수정 후 현재 값 응답. 민감정보(이메일/비번)는 절대 담지 않는다. */
public record ProfileResponse(
        String statusMessage,
        String themeColor,
        String accentColor
) {
    public static ProfileResponse from(User user) {
        return new ProfileResponse(user.getStatusMessage(), user.getThemeColor(), user.getAccentColor());
    }
}
