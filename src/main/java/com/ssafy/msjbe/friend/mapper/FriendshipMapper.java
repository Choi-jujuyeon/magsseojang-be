package com.ssafy.msjbe.friend.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.msjbe.friend.domain.Friendship;
import com.ssafy.msjbe.friend.dto.ReceivedRequestResponse;
import com.ssafy.msjbe.user.domain.User;

/** friendships 테이블 접근 계층. 실제 SQL은 FriendshipMapper.xml. */
@Mapper
public interface FriendshipMapper {

    /** 두 사용자 사이의 친구 관계 1건(방향 무관). 없으면 null. 요청 중복/상태 판정에 사용. */
    Friendship findBetween(@Param("a") Long a, @Param("b") Long b);

    /** id로 친구 관계 1건 조회(수락/거절 시 본인 확인용). */
    Friendship findById(Long id);

    /** 새 친구 요청(PENDING) 생성. 생성된 id가 friendship.id 에 채워진다. */
    void insertRequest(Friendship friendship);

    /** 거절(REJECTED)됐던 관계를 내 방향의 새 요청(PENDING)으로 되살린다. */
    void reactivateRequest(@Param("id") Long id,
                           @Param("requesterId") Long requesterId,
                           @Param("addresseeId") Long addresseeId);

    /** 상태 변경(수락/거절). 수락이면 acceptedAt 에 시각, 거절이면 null. */
    void updateStatus(@Param("id") Long id,
                      @Param("status") String status,
                      @Param("acceptedAt") LocalDateTime acceptedAt);

    /** 내가 받은 대기중(PENDING) 요청 목록(요청자 닉네임 포함). */
    List<ReceivedRequestResponse> findReceivedPending(Long meId);

    /** 내 친구 목록(상대 User 행). status = ACCEPTED 인 관계의 "상대편" 사용자들. */
    List<User> findFriends(Long meId);

    /** 친구 관계 삭제(친구 끊기). */
    void deleteById(Long id);
}
