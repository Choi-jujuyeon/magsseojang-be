package com.ssafy.msjbe.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.msjbe.auth.dto.LoginRequest;
import com.ssafy.msjbe.auth.dto.SignupRequest;
import com.ssafy.msjbe.auth.dto.TokenResponse;
import com.ssafy.msjbe.auth.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 인증 관련 공개 엔드포인트. SecurityConfig에서 /auth/** 는 permitAll 처리되어
 * 토큰 없이 접근할 수 있다(로그인하기 전 단계이므로 당연).
 */
@Tag(name = "Auth", description = "회원가입 / 로그인")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 회원가입. 성공 시 201 Created. */
    @Operation(summary = "회원가입", description = "이메일/비밀번호/닉네임으로 가입한다.")
    @PostMapping("/signup")
    public ResponseEntity<Void> signup(@Valid @RequestBody SignupRequest request) {
        authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /** 로그인. 성공 시 200 + accessToken. */
    @Operation(summary = "로그인", description = "성공 시 JWT accessToken을 발급한다.")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
