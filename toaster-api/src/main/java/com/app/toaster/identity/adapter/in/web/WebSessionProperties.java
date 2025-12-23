package com.app.toaster.identity.adapter.in.web;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param allowedOrigins 웹 클라이언트 origin (예: https://toaster.app). 쿠키로 동작하는 API 의 CSRF 방어에 쓴다
 * @param secureCookie   운영에서는 반드시 true (HTTPS 에서만 쿠키 전송)
 */
@ConfigurationProperties("toaster.web")
record WebSessionProperties(List<String> allowedOrigins, boolean secureCookie) {

    WebSessionProperties {
        allowedOrigins = allowedOrigins == null ? List.of() : List.copyOf(allowedOrigins);
    }
}
