package com.ssafy.msjbe.user.mapper;

import java.time.LocalDateTime;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.msjbe.user.domain.User;

/**
 * users 테이블 접근 계층(Repository 역할). 실제 SQL은 UserMapper.xml에 작성한다.
 * JPA의 JpaRepository와 달리 MyBatis는 메서드와 XML의 SQL을 namespace+id로 직접 연결한다.
 */
@Mapper
public interface UserMapper {

    /** 이메일로 회원 1명 조회. 없으면 null 반환(로그인/중복검사에 사용). */
    User findByEmail(String email);

    /** 회원 저장. 저장 후 생성된 PK가 user.id에 자동으로 채워진다(useGeneratedKeys). */
    void insert(User user);

    // ===== 커뮤니티(소셜 레이어)용 추가 메서드 =====

    /** id로 회원 1명 조회(커뮤니티 컬럼 포함). 없으면 null. */
    User findById(Long id);

    /** 친구 코드로 회원 1명 조회. 없으면 null(친구 요청 대상 찾기에 사용). */
    User findByFriendCode(String friendCode);

    /** 친구 코드 발급/갱신. (가입 시점이 아니라 첫 조회 시 lazy 발급에 사용) */
    void updateFriendCode(@Param("id") Long id, @Param("friendCode") String friendCode);

    /** 프로필(상태 메시지/테마색/강조색) 수정. */
    void updateProfile(@Param("id") Long id,
                       @Param("statusMessage") String statusMessage,
                       @Param("themeColor") String themeColor,
                       @Param("accentColor") String accentColor);

    /** 마지막 활동 시각 갱신(heartbeat). */
    void updateLastActiveAt(@Param("id") Long id, @Param("lastActiveAt") LocalDateTime lastActiveAt);
}
