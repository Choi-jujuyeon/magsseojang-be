package com.ssafy.msjbe.security.jwt;

import java.util.Date;
import java.util.UUID;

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

    /** 토큰 용도 구분 클레임. 리프레시 토큰을 액세스 토큰으로 오용하는 것을 막는다. */
    private static final String CLAIM_TYPE = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final SecretKey secretKey;
    private final long accessValiditySeconds;
    private final long refreshValiditySeconds;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-validity-seconds}") long accessValiditySeconds,
            @Value("${jwt.refresh-token-validity-seconds}") long refreshValiditySeconds) {
        // Base64로 인코딩된 시크릿을 디코딩해 HMAC-SHA 키로 만든다.
        // 키는 256bit(32byte) 이상이어야 HS256 서명이 가능하다.
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessValiditySeconds = accessValiditySeconds;
        this.refreshValiditySeconds = refreshValiditySeconds;
    }

    /** 액세스 토큰. email과 role을 담아 짧은 유효시간으로 발급한다(매 API 요청에 사용). */
    public String createAccessToken(String email, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessValiditySeconds * 1000);

        return Jwts.builder()
                .subject(email)              // sub 클레임
                .claim("role", role)         // 커스텀 클레임
                .claim(CLAIM_TYPE, TYPE_ACCESS)
                .issuedAt(now)               // iat
                .expiration(expiry)          // exp (만료 시각)
                .signWith(secretKey)         // 서명 (키 길이에 맞는 알고리즘 자동 선택)
                .compact();
    }

    /**
     * 리프레시 토큰. 긴 유효시간으로 발급하며 email만 담는다(role은 재발급 시 DB에서 다시 읽는다).
     * jti(고유 id)를 넣어 같은 초에 발급해도 토큰 문자열이 항상 달라지게 한다(DB UNIQUE 충돌 방지).
     */
    public String createRefreshToken(String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshValiditySeconds * 1000);

        return Jwts.builder()
                .subject(email)
                .id(UUID.randomUUID().toString())   // jti
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    /** 리프레시 토큰 유효시간(초). DB에 저장할 만료 시각 계산에 사용. */
    public long getRefreshTokenValiditySeconds() {
        return refreshValiditySeconds;
    }

    /** 액세스 토큰인가? (type 클레임이 없거나 access면 true → 구버전 토큰 호환) */
    public boolean isAccessToken(String token) {
        String type = parseClaims(token).get(CLAIM_TYPE, String.class);
        return type == null || TYPE_ACCESS.equals(type);
    }

    /** 리프레시 토큰인가? (재발급/로그아웃에서 액세스 토큰이 잘못 들어오는 것을 막는다) */
    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(parseClaims(token).get(CLAIM_TYPE, String.class));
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
