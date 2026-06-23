package com.ssafy.msjbe.auth.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ssafy.msjbe.auth.domain.RefreshToken;
import com.ssafy.msjbe.auth.dto.LoginRequest;
import com.ssafy.msjbe.auth.dto.SignupRequest;
import com.ssafy.msjbe.auth.dto.TokenResponse;
import com.ssafy.msjbe.auth.mapper.RefreshTokenMapper;
import com.ssafy.msjbe.profile.service.FriendCodeGenerator;
import com.ssafy.msjbe.security.CustomUserDetails;
import com.ssafy.msjbe.security.jwt.JwtUtil;
import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 회원가입/로그인/토큰 재발급/로그아웃 비즈니스 로직.
 *
 * 토큰 정책: 액세스 토큰(짧은 수명) + 리프레시 토큰(긴 수명, DB 저장).
 *  - 로그인  : 두 토큰 발급 + 리프레시 토큰 DB 저장
 *  - 재발급  : 유효한 리프레시 토큰 → 회전(옛 토큰 폐기, 새 쌍 발급·저장)
 *  - 로그아웃: 해당 리프레시 토큰 DB 삭제 → 즉시 무효화
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final FriendCodeGenerator friendCodeGenerator;

    /**
     * 회원가입:
     *  1) 이메일 중복 확인(애플리케이션 레벨 1차 방어. DB UNIQUE가 최종 방어선)
     *  2) 비밀번호를 BCrypt로 해싱 (절대 평문 저장 금지)
     *  3) 친구 초대 코드를 즉시 발급 (가입과 동시에 고유 코드 보유)
     *  4) ROLE_USER 권한으로 저장
     */
    @Transactional
    public void signup(SignupRequest request) {
        if (userMapper.findByEmail(request.email()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 가입된 이메일입니다.");
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .role("ROLE_USER")
                .friendCode(friendCodeGenerator.generateUniqueCode())
                .build();

        userMapper.insert(user);
    }

    /**
     * 로그인:
     *  1) AuthenticationManager에 이메일+평문비번을 던진다.
     *     -> 내부적으로 UserDetailsService로 사용자 로드 + PasswordEncoder로 비번 비교.
     *  2) 성공하면 인증된 사용자 정보로 액세스/리프레시 토큰을 발급한다.
     *  3) 실패하면 AuthenticationException -> 401로 변환.
     */
    @Transactional
    public TokenResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));

            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
            return issueTokens(principal.getUser());

        } catch (AuthenticationException e) {
            // 어떤 실패든(없는 이메일/틀린 비번) 동일 메시지로 응답해 정보 노출을 막는다.
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
    }

    /**
     * 토큰 재발급(회전):
     *  1) 리프레시 토큰의 서명/만료/용도(type)를 검증한다.
     *  2) DB에 그 토큰이 살아있는지 확인한다(없으면 로그아웃됐거나 이미 회전된 토큰).
     *  3) 회전: 쓰인 리프레시 토큰을 폐기하고 새 액세스/리프레시 쌍을 발급·저장한다.
     */
    @Transactional
    public TokenResponse refresh(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "유효하지 않은 리프레시 토큰입니다.");
        }

        RefreshToken stored = refreshTokenMapper.findByToken(refreshToken);
        if (stored == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "만료되었거나 무효화된 리프레시 토큰입니다.");
        }

        User user = userMapper.findByEmail(jwtUtil.getEmail(refreshToken));
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "사용자를 찾을 수 없습니다.");
        }

        // 회전: 한 번 쓴 리프레시 토큰은 즉시 폐기한다(탈취·재사용 방어).
        refreshTokenMapper.deleteByToken(refreshToken);
        return issueTokens(user);
    }

    /** 로그아웃: 전달한 리프레시 토큰을 DB에서 삭제해 즉시 무효화한다(액세스 토큰은 짧아 곧 만료). */
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenMapper.deleteByToken(refreshToken);
    }

    /** 액세스/리프레시 토큰을 발급하고 리프레시 토큰을 DB에 저장한다. */
    private TokenResponse issueTokens(User user) {
        String accessToken = jwtUtil.createAccessToken(user.getEmail(), user.getRole());
        String refreshToken = jwtUtil.createRefreshToken(user.getEmail());

        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenValiditySeconds());
        refreshTokenMapper.insert(RefreshToken.builder()
                .userId(user.getId())
                .token(refreshToken)
                .expiresAt(expiresAt)
                .build());

        return TokenResponse.of(accessToken, refreshToken);
    }
}
