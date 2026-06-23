package com.ssafy.msjbe.auth.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.msjbe.auth.domain.RefreshToken;

/**
 * refresh_tokens 테이블 접근 계층. 실제 SQL은 RefreshTokenMapper.xml에 작성한다.
 */
@Mapper
public interface RefreshTokenMapper {

    /** 발급한 리프레시 토큰을 저장한다(로그인 / 회전 시). */
    void insert(RefreshToken refreshToken);

    /** 토큰 원문으로 1건 조회. 없으면 null(= 로그아웃됐거나 이미 회전된 토큰). */
    RefreshToken findByToken(String token);

    /** 특정 토큰 1건 폐기(회전 / 로그아웃). */
    void deleteByToken(String token);

    /** 한 사용자의 모든 리프레시 토큰 폐기(전체 로그아웃 등). */
    void deleteByUserId(Long userId);
}
