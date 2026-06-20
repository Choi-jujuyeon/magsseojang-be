package com.ssafy.msjbe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Swagger(OpenAPI) 문서 설정.
 *
 * 핵심: "bearerAuth"라는 보안 스키마를 정의해두면 Swagger UI 우측 상단에 [Authorize] 버튼이 생긴다.
 *       거기에 로그인으로 받은 JWT를 한 번 넣으면, 이후 보호된 API 호출에 자동으로
 *       "Authorization: Bearer {token}" 헤더가 붙는다 → UI에서 바로 인증 테스트 가능.
 *
 * 여기서는 스키마를 "정의"만 하고, 어떤 API에 적용할지는 각 컨트롤러의
 * @SecurityRequirement(name = "bearerAuth") 로 지정한다(공개 API엔 자물쇠가 안 붙도록).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        String schemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("MSJ API")
                        .version("v1")
                        .description("회원가입 / 로그인 / 내 정보 조회 API 문서"))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP) // HTTP 인증 방식
                                .scheme("bearer")               // Bearer 토큰
                                .bearerFormat("JWT")));         // 형식 표기(문서용)
    }
}
