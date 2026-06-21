package com.ssafy.msjbe.profile.service;

import java.security.SecureRandom;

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

    private static final String CODE_PREFIX = "MSJ-";
    // 헷갈리는 문자(0/O, 1/I)는 뺀 영문 대문자 + 숫자 집합.
    private static final char[] CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int CODE_BODY_LEN = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 내 친구 코드 조회. 아직 없으면(가입은 했지만 코드 미발급) 그 자리에서 고유 코드를 발급·저장한다.
     * → 사용자 입장에선 "항상 코드가 있다". (가입 시 자동 발급과 사실상 동일한 효과)
     */
    @Transactional
    public String getOrIssueFriendCode(User me) {
        if (me.getFriendCode() != null && !me.getFriendCode().isBlank()) {
            return me.getFriendCode();
        }
        String code = generateUniqueCode();
        userMapper.updateFriendCode(me.getId(), code);
        return code;
    }

    /** 프로필 수정 후 최신 값을 돌려준다. */
    @Transactional
    public ProfileResponse updateProfile(Long meId, ProfileUpdateRequest request) {
        userMapper.updateProfile(meId, request.statusMessage(), request.themeColor(), request.accentColor());
        return ProfileResponse.from(userMapper.findById(meId));
    }

    /** DB에 없는 코드가 나올 때까지 재시도해 고유성을 보장한다. */
    private String generateUniqueCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = randomCode();
            if (userMapper.findByFriendCode(candidate) == null) {
                return candidate;
            }
        }
        // 사실상 도달 불가(32^6 조합). 그래도 충돌이 계속되면 명확히 실패시킨다.
        throw new IllegalStateException("친구 코드 발급에 실패했습니다. 다시 시도해 주세요.");
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_PREFIX);
        for (int i = 0; i < CODE_BODY_LEN; i++) {
            sb.append(CODE_CHARS[RANDOM.nextInt(CODE_CHARS.length)]);
        }
        return sb.toString();
    }
}
