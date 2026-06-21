package com.ssafy.msjbe.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 커뮤니티 API(/me, /friends, /presence, /talismans)와 기존 /auth, /user 까지 모두 포함하도록 전체 경로 허용.
        // PATCH(/me/profile, /talismans/{id}/read)와 프리플라이트 OPTIONS 도 허용 메서드에 추가.
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")  // Vue 주소
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}