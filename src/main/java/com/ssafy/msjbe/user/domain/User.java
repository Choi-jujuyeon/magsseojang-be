package com.ssafy.msjbe.user.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원 도메인. DB의 users 테이블 한 행과 1:1로 대응한다.
 *
 * - @NoArgsConstructor : MyBatis가 SELECT 결과를 매핑할 때 사용(기본 생성자 + 필드 주입).
 * - @Builder/@AllArgsConstructor : 회원가입 시 새 User를 만들 때 가독성 있게 생성하기 위함.
 * - 세터(setter)를 두지 않아 외부에서 함부로 상태를 바꾸지 못하게 한다(불변에 가깝게 유지).
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String email;     // 로그인 아이디로 사용
    private String password;  // BCrypt로 암호화된 해시값 (평문 저장 금지)
    private String nickname;
    private String role;      // 권한 문자열. Spring Security 관례상 "ROLE_" 접두사 사용
    private LocalDateTime createdAt;

    // ↓↓↓ 커뮤니티(소셜 레이어) 확장 필드. users 테이블의 동명 컬럼과 매핑된다. ↓↓↓
    private String friendCode;          // 고유 친구 코드(예: MSJ-AB12CD)
    private String themeColor;          // 프로필 테마색(hex)
    private String accentColor;         // 강조색(hex)
    private String statusMessage;       // 한 줄 상태 메시지
    private LocalDateTime lastActiveAt; // 마지막 활동 시각(폴링 판정용)
}
