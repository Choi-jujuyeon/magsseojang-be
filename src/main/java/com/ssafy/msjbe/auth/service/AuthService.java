package com.ssafy.msjbe.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ssafy.msjbe.auth.dto.LoginRequest;
import com.ssafy.msjbe.auth.dto.SignupRequest;
import com.ssafy.msjbe.auth.dto.TokenResponse;
import com.ssafy.msjbe.security.CustomUserDetails;
import com.ssafy.msjbe.security.jwt.JwtUtil;
import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 회원가입/로그인 비즈니스 로직.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /**
     * 회원가입:
     *  1) 이메일 중복 확인(애플리케이션 레벨 1차 방어. DB UNIQUE가 최종 방어선)
     *  2) 비밀번호를 BCrypt로 해싱 (절대 평문 저장 금지)
     *  3) ROLE_USER 권한으로 저장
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
                .build();

        userMapper.insert(user);
    }

    /**
     * 로그인:
     *  1) AuthenticationManager에 이메일+평문비번을 던진다.
     *     -> 내부적으로 UserDetailsService로 사용자 로드 + PasswordEncoder로 비번 비교.
     *  2) 성공하면 인증된 사용자 정보로 JWT를 발급.
     *  3) 실패하면 AuthenticationException -> 401로 변환.
     */
    public TokenResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));

            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
            User user = principal.getUser();

            String token = jwtUtil.createToken(user.getEmail(), user.getRole());
            return TokenResponse.bearer(token);

        } catch (AuthenticationException e) {
            // 어떤 실패든(없는 이메일/틀린 비번) 동일 메시지로 응답해 정보 노출을 막는다.
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
    }
}
