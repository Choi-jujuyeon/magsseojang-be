package com.ssafy.msjbe.presence.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 활동 상태(폴링) 비즈니스 로직.
 * 프론트가 막써장 작성 중 30초마다 heartbeat 를 호출하면 last_active_at 을 현재 시각으로 갱신한다.
 * 친구 목록의 isActive 판정(2분 이내)이 이 값을 본다.
 */
@Service
@RequiredArgsConstructor
public class PresenceService {

    private final UserMapper userMapper;

    @Transactional
    public LocalDateTime heartbeat(Long meId) {
        LocalDateTime now = LocalDateTime.now();
        userMapper.updateLastActiveAt(meId, now);
        return now;
    }
}
