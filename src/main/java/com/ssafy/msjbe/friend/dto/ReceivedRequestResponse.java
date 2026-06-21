package com.ssafy.msjbe.friend.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 내가 "받은" 대기중(PENDING) 친구 요청 항목.
 * MyBatis가 friendships ⨝ users 조인 결과를 필드에 직접 매핑한다(record가 아닌 클래스인 이유).
 */
@Getter
@NoArgsConstructor
public class ReceivedRequestResponse {

    private Long id;                 // 친구 요청(friendship) id → accept/reject 에 사용
    private Long requesterId;        // 요청 보낸 사람 id
    private String requesterNickname;// 요청 보낸 사람 닉네임
    private LocalDateTime createdAt;
}
