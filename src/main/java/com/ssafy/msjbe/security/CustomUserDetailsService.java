package com.ssafy.msjbe.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ssafy.msjbe.user.domain.User;
import com.ssafy.msjbe.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * Spring Security가 "이메일로 사용자를 찾아오라"고 호출하는 지점.
 * 로그인(AuthenticationManager) 과정에서 DaoAuthenticationProvider가 이 클래스를 사용한다.
 *
 * 주의: 비밀번호 비교는 여기서 하지 않는다. 우리는 사용자를 "찾아서" 돌려줄 뿐이고,
 *       실제 비밀번호 매칭은 Provider가 PasswordEncoder로 수행한다(관심사 분리).
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userMapper.findByEmail(email);
        if (user == null) {
            // 사용자가 없으면 예외. Provider가 이를 BadCredentials로 변환해 외부엔 동일 메시지로 보인다.
            throw new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + email);
        }
        return new CustomUserDetails(user);
    }
}
