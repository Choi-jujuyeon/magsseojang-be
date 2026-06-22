package com.ssafy.msjbe.profile.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.msjbe.profile.dto.ProfileResponse;
import com.ssafy.msjbe.profile.dto.ProfileUpdateRequest;
import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 내 프로필 / 친구 코드 비즈니스 로직.
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserMapper userMapper;
    private final FriendCodeGenerator friendCodeGenerator;

    /**
     * 내 친구 코드 조회. 가입 시 자동 발급되므로 보통은 그대로 반환한다.
     * 코드가 없는 기존(레거시) 회원만 그 자리에서 고유 코드를 발급·저장한다(안전망).
     */
    @Transactional
    public String getOrIssueFriendCode(User me) {
        if (me.getFriendCode() != null && !me.getFriendCode().isBlank()) {
            return me.getFriendCode();
        }
        String code = friendCodeGenerator.generateUniqueCode();
        userMapper.updateFriendCode(me.getId(), code);
        return code;
    }

    /** 프로필 수정 후 최신 값을 돌려준다. */
    @Transactional
    public ProfileResponse updateProfile(Long meId, ProfileUpdateRequest request) {
        userMapper.updateProfile(meId, request.statusMessage(), request.themeColor(), request.accentColor());
        return ProfileResponse.from(userMapper.findById(meId));
    }
}
