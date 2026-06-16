package com.ssafy.msjbe.user;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.dto.UserResponse;
import com.ssafy.msjbe.user.mapper.UserMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * 인증이 필요한 보호된 엔드포인트. SecurityConfig의 anyRequest().authenticated() 규칙이 적용된다.
 * 토큰이 없으면 JwtAuthenticationFilter가 인증을 심지 못하고 -> 401로 차단된다.
 */
@Tag(name = "User", description = "사용자 정보")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    /**
     * 현재 로그인한 사용자 정보 조회.
     * Authentication은 JwtAuthenticationFilter가 SecurityContext에 심어둔 인증 객체이며,
     * getName()으로 토큰에서 꺼낸 email을 얻는다. 그 email로 DB의 최신 정보를 조회한다.
     */
    @Operation(summary = "내 정보 조회", description = "JWT 토큰의 사용자 정보를 반환한다. (인증 필요)")
    @SecurityRequirement(name = "bearerAuth") // 이 API에만 자물쇠 표시 + Authorize 토큰 적용
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        String email = authentication.getName();

        User user = userMapper.findByEmail(email);
        if (user == null) {
            // 토큰은 유효하나 해당 사용자가 삭제된 경우 등
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.");
        }

        return ResponseEntity.ok(UserResponse.from(user));
    }
}
