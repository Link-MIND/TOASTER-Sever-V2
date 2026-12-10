package com.app.toaster.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 토큰 검증이 끝난 바로 뒤(Security 필터 체인 안)에서 사용자 id 를 MDC 와 요청 속성에 남긴다.
 * 이후 service.log 의 모든 줄과 access.log 에 userId 가 붙는다. 정리는 {@link AccessLogFilter} 가 한다.
 */
public class AuthenticatedUserLogFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken token) {
            String userId = token.getToken().getSubject();
            MDC.put(AccessLogFilter.MDC_USER_ID, userId);
            request.setAttribute(AccessLogFilter.USER_ID_ATTRIBUTE, userId);
        }
        chain.doFilter(request, response);
    }
}
