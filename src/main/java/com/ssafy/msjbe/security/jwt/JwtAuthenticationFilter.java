package com.ssafy.msjbe.security.jwt;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 모든 요청에서 1번씩 실행되는 필터(OncePerRequestFilter).
 * Authorization 헤더의 Bearer 토큰을 검사해, 유효하면 SecurityContext에 인증정보를 심는다.
 *
 * 핵심: 여기서 DB를 조회하지 않는다. 토큰 안의 email/role만으로 인증을 구성한다(= stateless).
 *       토큰이 없거나 틀려도 여기서 막지 않는다. 그냥 인증을 안 심을 뿐이고,
 *       실제 접근 차단은 뒤쪽 인가(authorizeHttpRequests) 단계가 담당한다(관심사 분리).
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = resolveToken(request);

        // 액세스 토큰만 인증으로 인정한다. 리프레시 토큰을 Authorization 헤더로 보내도 통과시키지 않는다.
        if (token != null && jwtUtil.validateToken(token) && jwtUtil.isAccessToken(token)) {
            String email = jwtUtil.getEmail(token);
            String role = jwtUtil.getRole(token);

            // principal=email, credentials=null(이미 검증됨), authorities=role
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email, null, List.of(new SimpleGrantedAuthority(role)));

            // 이 줄이 "지금 이 요청은 인증된 사용자"라고 선언하는 부분.
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 다음 필터로 넘긴다. (인증 심기에 실패해도 체인은 계속 진행)
        filterChain.doFilter(request, response);
    }

    /** "Authorization: Bearer xxx" 헤더에서 토큰 부분만 잘라낸다. */
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(AUTH_HEADER);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
