package com.ssafy.msjbe.profile.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 프로필 수정 요청. 세 값 모두 선택(보낸 값으로 통째 교체).
 * 색상은 #RGB / #RRGGBB 형식의 hex 만 허용한다.
 */
public record ProfileUpdateRequest(

        @Size(max = 100, message = "상태 메시지는 100자 이하여야 합니다.")
        String statusMessage,

        @Pattern(regexp = "^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$", message = "themeColor 는 hex 색상이어야 합니다.")
        String themeColor,

        @Pattern(regexp = "^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$", message = "accentColor 는 hex 색상이어야 합니다.")
        String accentColor
) {
}
