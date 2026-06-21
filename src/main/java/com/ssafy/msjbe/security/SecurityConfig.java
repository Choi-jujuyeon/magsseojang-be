package com.ssafy.msjbe.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ssafy.msjbe.security.jwt.JwtAuthenticationFilter;
import com.ssafy.msjbe.security.jwt.JwtUtil;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Spring Security 핵심 설정. Spring Boot 4 / Security 7 방식(SecurityFilterChain 빈 + 람다 DSL).
 * 과거 튜토리얼의 WebSecurityConfigurerAdapter는 삭제되었으니 사용하지 않는다.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    /** 비밀번호 단방향 암호화기. 회원가입 시 해싱, 로그인 시 비교에 사용. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 로그인 인증의 "엔진". 내부 구조를 직접 조립해서 흐름을 드러냈다:
     *   ProviderManager(여러 Provider를 들고 있음)
     *     └ DaoAuthenticationProvider
     *           ├ UserDetailsService : 이메일로 사용자 로드
     *           └ PasswordEncoder    : 입력 비번 vs 저장된 해시 비교
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CORS 활성화: WebMvc 의 CorsConfig 설정을 보안 필터 단계에서도 적용한다.
            // (없으면 프리플라이트 OPTIONS 가 인가 단계에서 막혀 브라우저 호출이 실패함)
            .cors(Customizer.withDefaults())
            // JWT는 브라우저 세션/쿠키 기반 CSRF 공격 대상이 아니므로 비활성화
            .csrf(csrf -> csrf.disable())
            // 서버는 세션을 만들지 않는다. 인증 상태는 매 요청 토큰으로만 판단(STATELESS)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 엔드포인트별 접근 규칙 (위에서부터 매칭)
            .authorizeHttpRequests(auth -> auth
                // 컨트롤러가 던진 4xx(409/404/403/400)는 내부적으로 /error 로 ERROR 디스패치된다.
                // 이 디스패치도 보안 필터를 타기 때문에, 허용하지 않으면 모든 에러가 401로 덮인다.
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/auth/**").permitAll()          // 회원가입/로그인은 누구나
                .requestMatchers("/api/test", "/api/test/db").permitAll() // 기존 테스트 엔드포인트 유지
                // Swagger UI / OpenAPI 문서는 인증 없이 접근 허용 (안 열면 401로 막힘)
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                 "/v3/api-docs", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()                     // 그 외 전부 인증 필요
            )
            // 인증 안 된 요청이 보호 자원에 접근하면 401을 반환(기본 로그인페이지 리다이렉트 대신)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) ->
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "인증이 필요합니다."))
            )
            // 우리 JWT 필터를 username/password 필터보다 "앞"에 끼워 넣는다.
            .addFilterBefore(new JwtAuthenticationFilter(jwtUtil),
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
