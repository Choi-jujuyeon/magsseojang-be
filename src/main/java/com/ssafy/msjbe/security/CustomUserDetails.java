package com.ssafy.msjbe.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ssafy.msjbe.user.domain.User;

import lombok.Getter;

/**
 * 우리 도메인 User를 Spring Security가 이해하는 UserDetails로 감싸는 어댑터.
 *
 * 로그인 시 AuthenticationManager(=DaoAuthenticationProvider)가
 *   1) UserDetailsService로 이 객체를 받아오고
 *   2) getPassword()의 해시와 입력 비밀번호를 PasswordEncoder로 비교한다.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    /** 사용자의 권한 목록. 우리는 role 문자열 하나를 권한으로 변환한다. */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(user.getRole()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();   // DB에 저장된 BCrypt 해시
    }

    /** Spring Security가 말하는 "username" = 우리의 로그인 아이디 = email */
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    // 아래 계정 상태 플래그들: 만료/잠금 기능을 쓰지 않으므로 모두 true(정상)로 둔다.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
