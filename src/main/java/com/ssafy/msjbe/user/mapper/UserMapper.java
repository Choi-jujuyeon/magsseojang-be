package com.ssafy.msjbe.user.mapper;

import org.apache.ibatis.annotations.Mapper;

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
}
