package com.ssafy.msjbe.profile;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.msjbe.common.CurrentUser;
import com.ssafy.msjbe.profile.dto.FriendCodeResponse;
import com.ssafy.msjbe.profile.dto.ProfileResponse;
import com.ssafy.msjbe.profile.dto.ProfileUpdateRequest;
import com.ssafy.msjbe.profile.service.ProfileService;
import com.ssafy.msjbe.user.domain.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 내 프로필 / 친구 코드. 모두 토큰 주인(나) 기준으로 동작한다.
 */
@Tag(name = "Profile", description = "내 프로필 / 친구 코드")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final CurrentUser currentUser;

    @Operation(summary = "내 친구 코드 조회", description = "없으면 즉시 고유 코드를 발급해 반환한다.")
    @GetMapping("/friend-code")
    public ResponseEntity<FriendCodeResponse> friendCode(Authentication authentication) {
        User me = currentUser.get(authentication);
        String code = profileService.getOrIssueFriendCode(me);
        return ResponseEntity.ok(new FriendCodeResponse(code));
    }

    @Operation(summary = "내 프로필 수정", description = "상태 메시지/테마색/강조색을 수정한다.")
    @PatchMapping("/profile")
    public ResponseEntity<ProfileResponse> updateProfile(Authentication authentication,
                                                         @Valid @RequestBody ProfileUpdateRequest request) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(profileService.updateProfile(meId, request));
    }
}
