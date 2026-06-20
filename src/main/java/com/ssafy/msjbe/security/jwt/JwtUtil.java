package com.ssafy.msjbe.security.jwt;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * JWT 생성/검증 담당. 비밀키와 만료시간을 application-local.yml에서 주입받는다.
 *
 * 토큰 구조: header.payload.signature
 *  - payload(claims)에 subject(email)와 role을 담는다.
 *  - signature는 비밀키(secretKey)로 서명 → 서버만 위조 여부를 검증할 수 있다.
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long validitySeconds;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-validity-seconds}") long validitySeconds) {
        // Base64로 인코딩된 시크릿을 디코딩해 HMAC-SHA 키로 만든다.
        // 키는 256bit(32byte) 이상이어야 HS256 서명이 가능하다.
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.validitySeconds = validitySeconds;
    }

    /** 로그인 성공 시 호출. email과 role을 담은 서명된 토큰 문자열을 만든다. */
    public String createToken(String email, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + validitySeconds * 1000);

        return Jwts.builder()
                .subject(email)          // sub 클레임
                .claim("role", role)     // 커스텀 클레임
                .issuedAt(now)           // iat
                .expiration(expiry)      // exp (만료 시각)
                .signWith(secretKey)     // 서명 (키 길이에 맞는 알고리즘 자동 선택)
                .compact();
    }

    /** 서명/만료/형식을 모두 검증. 유효하면 true, 어떤 이유로든 실패하면 false. */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 만료(ExpiredJwtException), 변조(SignatureException), 형식오류 등 모두 여기로 들어온다.
            return false;
        }
    }

    /** 토큰에서 email(subject) 추출. */
    public String getEmail(String token) {
        return parseClaims(token).getSubject();
    }

    /** 토큰에서 role 클레임 추출. */
    public String getRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    /** 서명을 검증하면서 payload(Claims)를 꺼낸다. 검증 실패 시 예외가 던져진다. */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
