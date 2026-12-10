package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.common.security.JwtProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * 웹 클라이언트의 refresh token 쿠키와 Origin 검사.
 *
 * <p>쿠키는 HttpOnly(스크립트가 못 읽음) + SameSite=Lax + Path=/api/v1/auth/web 으로, 재발급·로그아웃 요청에만 실린다.
 * 쿠키는 브라우저가 자동으로 보내므로, 이 경로들은 Origin 헤더가 허용 목록에 있을 때만 처리한다 (CSRF 방어).
 */
@Component
@EnableConfigurationProperties(WebSessionProperties.class)
class WebSession {

    static final String COOKIE_NAME = "toaster_rt";
    static final String COOKIE_PATH = "/api/v1/auth/web";

    private final WebSessionProperties properties;
    private final JwtProperties jwtProperties;

    WebSession(WebSessionProperties properties, JwtProperties jwtProperties) {
        this.properties = properties;
        this.jwtProperties = jwtProperties;
    }

    void requireAllowedOrigin(HttpServletRequest request) {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin == null || !properties.allowedOrigins().contains(origin)) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
    }

    String refreshCookie(String refreshToken) {
        return base(refreshToken).maxAge(jwtProperties.refreshTokenTtl()).build().toString();
    }

    String clearedCookie() {
        return base("").maxAge(0).build().toString();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(properties.secureCookie())
                .sameSite("Lax")
                .path(COOKIE_PATH);
    }
}
