package com.ssafy.msjbe.common;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * "지금 요청을 보낸 로그인 사용자"를 꺼내는 공용 헬퍼.
 *
 * 인증은 이미 구현돼 있다(JwtAuthenticationFilter가 SecurityContext에 인증을 심어 둠).
 * 토큰의 subject = email 이므로, email 로 DB의 User 를 조회해 돌려준다.
 * 커뮤니티의 모든 컨트롤러가 "내 id"를 얻을 때 이 한 곳만 사용하면 된다(중복 제거).
 */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserMapper userMapper;

    /**
     * 현재 로그인 사용자 전체 정보(커뮤니티 컬럼 포함).
     * 토큰의 email 로 id 를 찾고(findByEmail), 그 id 로 전체 컬럼을 조회한다(findById).
     * → 로그인 전용 findByEmail 은 건드리지 않아, 컬럼 추가 전에도 로그인은 그대로 동작한다.
     */
    public User get(Authentication authentication) {
        String email = authentication.getName();   // 토큰에서 꺼낸 email
        User base = userMapper.findByEmail(email);
        if (base == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.");
        }
        return userMapper.findById(base.getId());   // 커뮤니티 컬럼까지 채운 최신 정보
    }

    /** 현재 로그인 사용자의 id 만 필요할 때 쓰는 단축 메서드. */
    public Long id(Authentication authentication) {
        return get(authentication).getId();
    }
}
