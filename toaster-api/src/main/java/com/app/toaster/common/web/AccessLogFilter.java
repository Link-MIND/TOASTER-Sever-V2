package com.app.toaster.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

/**
 * API 요청마다 access.log (logger {@value #ACCESS_LOGGER}) 에 한 줄을 남긴다.
 * 요청 ID 를 MDC 에 넣어 service.log 의 줄과 이어 볼 수 있게 하고, 응답 헤더 {@value #REQUEST_ID_HEADER} 로도 돌려준다.
 *
 * <p>개인정보·비밀값이 섞일 수 있는 쿼리 문자열, 본문, 헤더(토큰)는 남기지 않는다.
 * 경로는 매칭된 패턴(/api/v1/links/{linkId})으로 남기고, 컨트롤러에 닿지 못한 요청(401, 404)은 id·토큰처럼 보이는 구간을 가린다.
 */
public class AccessLogFilter extends OncePerRequestFilter {

    public static final String ACCESS_LOGGER = "ACCESS";
    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String MDC_REQUEST_ID = "requestId";
    public static final String MDC_USER_ID = "userId";
    static final String USER_ID_ATTRIBUTE = AccessLogFilter.class.getName() + ".userId";
    static final String ERROR_CODE_ATTRIBUTE = AccessLogFilter.class.getName() + ".errorCode";

    private static final Logger access = LoggerFactory.getLogger(ACCESS_LOGGER);
    private static final Pattern SAFE_REQUEST_ID = Pattern.compile("[A-Za-z0-9._-]{8,64}");
    private static final Pattern NUMERIC = Pattern.compile("\\d+");
    private static final int MAX_USER_AGENT = 200;
    private static final int MAX_PATH = 200;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = requestId(request);
        MDC.put(MDC_REQUEST_ID, requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);
        long started = System.nanoTime();
        boolean failed = false;
        try {
            chain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException e) {
            failed = true;
            throw e;
        } finally {
            try {
                // 접근 로그는 userId 를 필드로 직접 싣는다. MDC 에도 있으면 JSON 에 같은 이름이 두 번 나와 그 줄이 버려진다
                MDC.remove(MDC_USER_ID);
                if (!request.getRequestURI().startsWith("/actuator/")) {
                    log(request, failed ? 500 : response.getStatus(), (System.nanoTime() - started) / 1_000_000);
                }
            } finally {
                MDC.remove(MDC_REQUEST_ID);
                MDC.remove(MDC_USER_ID);
            }
        }
    }

    private static void log(HttpServletRequest request, int status, long durationMs) {
        String route = route(request);
        var event = (status >= 500 ? access.atWarn() : access.atInfo())
                .addKeyValue("method", request.getMethod())
                .addKeyValue("route", route)
                .addKeyValue("api", api(request))
                .addKeyValue("status", status)
                .addKeyValue("durationMs", durationMs)
                .addKeyValue("clientIp", request.getRemoteAddr());
        Object userId = request.getAttribute(USER_ID_ATTRIBUTE);
        if (userId != null) {
            event = event.addKeyValue("userId", userId);
        }
        Object errorCode = request.getAttribute(ERROR_CODE_ATTRIBUTE);
        if (errorCode != null) {
            event = event.addKeyValue("errorCode", errorCode);
        }
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null) {
            event = event.addKeyValue("userAgent", truncate(userAgent, MAX_USER_AGENT));
        }
        event.log("{} {} {} {}ms", request.getMethod(), route, status, durationMs);
    }

    private static String requestId(HttpServletRequest request) {
        String incoming = request.getHeader(REQUEST_ID_HEADER);
        return incoming != null && SAFE_REQUEST_ID.matcher(incoming).matches() ? incoming : UUID.randomUUID().toString();
    }

    private static String route(HttpServletRequest request) {
        if (request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE) instanceof String pattern) {
            return pattern;
        }
        return maskPath(request.getRequestURI());
    }

    /**
     * 컨트롤러에 닿지 못한 요청의 경로에서 숫자 id 는 {id}, 16자 이상 구간(토큰 등)은 {token} 으로 가린다.
     */
    static String maskPath(String path) {
        String masked = Arrays.stream(path.split("/", -1))
                .map(segment -> NUMERIC.matcher(segment).matches() ? "{id}" : segment.length() >= 16 ? "{token}" : segment)
                .collect(Collectors.joining("/"));
        return truncate(masked, MAX_PATH);
    }

    private static String api(HttpServletRequest request) {
        if (request.getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE) instanceof HandlerMethod handler) {
            return handler.getBeanType().getSimpleName() + "#" + handler.getMethod().getName();
        }
        return "-";
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
