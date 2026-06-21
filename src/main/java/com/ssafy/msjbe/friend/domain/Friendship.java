package com.ssafy.msjbe.friend.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 친구 관계 한 행. friendships 테이블과 1:1 대응.
 * 친구 목록 = 내가 requester 또는 addressee 이면서 status = ACCEPTED 인 모든 행.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Friendship {

    private Long id;
    private Long requesterId;       // 요청 보낸 유저
    private Long addresseeId;       // 요청 받은 유저
    private String status;          // PENDING | ACCEPTED | REJECTED
    private LocalDateTime createdAt;
    private LocalDateTime acceptedAt;
}
