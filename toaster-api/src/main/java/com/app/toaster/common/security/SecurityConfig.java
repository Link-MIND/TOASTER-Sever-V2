package com.app.toaster.common.security;

import com.app.toaster.common.web.AuthenticatedUserLogFilter;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {

    private static final String[] PUBLIC_PATHS = {
            "/api/v1/auth/sign-in",
            "/api/v1/auth/reissue",
            "/api/v1/auth/web/sign-in",
            "/api/v1/auth/web/reissue",
            "/api/v1/auth/guest",          // 로그인 없이 시작하기 (IP 당 시간 제한)
            "/api/v1/auth/web/guest",
            "/api/v1/rewards/admob/ssv",   // AdMob 서버가 부른다. 서명으로 확인
            "/actuator/health"
    };

    /** 구 앱(legacy 모듈)의 로그인·재발급·토큰 확인(iOS 공유 확장). 옛 경로라 /api/v1 아래가 아니다 */
    private static final String[] LEGACY_PUBLIC_PATHS = {"/auth", "/auth/token", "/auth/token/health"};

    /** 구 앱은 토큰을 Authorization 이 아니라 이 헤더에 담는다 */
    static final String LEGACY_ACCESS_TOKEN_HEADER = "accessToken";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        .requestMatchers(HttpMethod.POST, LEGACY_PUBLIC_PATHS).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/invites/*").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(tokenResolver())
                        .jwt(jwt -> { }))
                // 토큰 검증 직후 사용자 id 를 로그(MDC)에 붙인다
                .addFilterAfter(new AuthenticatedUserLogFilter(), BearerTokenAuthenticationFilter.class)
                .build();
    }

    /**
     * 표준 Authorization: Bearer 를 먼저 보고, 없으면 구 앱의 accessToken 헤더를 본다.
     * 어느 쪽이든 같은 v2 JWT 로 검증하므로 구 앱도 legacy 모듈이 발급한 v2 토큰만 통과한다.
     */
    static BearerTokenResolver tokenResolver() {
        DefaultBearerTokenResolver standard = new DefaultBearerTokenResolver();
        return request -> {
            String token = standard.resolve(request);
            if (token != null) {
                return token;
            }
            String legacy = request.getHeader(LEGACY_ACCESS_TOKEN_HEADER);
            return legacy == null || legacy.isBlank() ? null : legacy.strip();
        };
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey(properties))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(TokenClaims.ISSUER));
        return decoder;
    }

    @Bean
    JwtEncoder jwtEncoder(JwtProperties properties) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey(properties)));
    }

    private static SecretKey secretKey(JwtProperties properties) {
        return new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
