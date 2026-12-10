package com.app.toaster.common.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

/**
 * @WebMvcTest 슬라이스에 운영과 같은 보안 설정(JWT 리소스 서버, 공개 경로)을 붙인다.
 * SecurityConfig 가 package-private 이라 같은 패키지에 둔다.
 */
@TestConfiguration
@EnableWebSecurity
@Import(SecurityConfig.class)
@EnableConfigurationProperties(JwtProperties.class)
public class ControllerTestSecurity {
}
