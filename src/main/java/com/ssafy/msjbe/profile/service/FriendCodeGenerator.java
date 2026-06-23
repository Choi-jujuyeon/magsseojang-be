package com.ssafy.msjbe.profile.service;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 친구 코드 생성기.
 * 회원가입(AuthService) 시 즉시 발급과, 기존 회원의 lazy 발급(ProfileService) 양쪽에서 공유한다.
 * 헷갈리는 문자(0/O, 1/I)를 뺀 문자 집합으로 'MSJ-XXXXXX' 형태의 코드를 만들고,
 * DB에 없는 값이 나올 때까지 재시도해 고유성을 보장한다.
 */
@Component
@RequiredArgsConstructor
public class FriendCodeGenerator {

    private final UserMapper userMapper;

    private static final String CODE_PREFIX = "MSJ-";
    // 헷갈리는 문자(0/O, 1/I)는 뺀 영문 대문자 + 숫자 집합.
    private static final char[] CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int CODE_BODY_LEN = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** DB에 없는 코드가 나올 때까지 재시도해 고유성을 보장한다. */
    public String generateUniqueCode() {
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
