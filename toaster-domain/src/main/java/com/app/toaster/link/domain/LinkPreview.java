package com.app.toaster.link.domain;

import com.app.toaster.common.url.LinkUrl;
import java.time.Duration;
import java.time.Instant;

/**
 * URL 단위 OG 미리보기 캐시. 같은 URL 을 저장한 사용자끼리 공유한다.
 *
 * @param frameable iframe 으로 임베드 가능한지 (X-Frame-Options / CSP frame-ancestors 기준).
 *                  네이티브 WKWebView/WebView 로 직접 여는 경우에는 이 값과 상관없이 열린다.
 */
public record LinkPreview(
        String urlHash,
        String title,
        String description,
        String imageUrl,
        String siteName,
        boolean frameable,
        Instant fetchedAt
) {

    private static final Duration TIME_TO_LIVE = Duration.ofDays(7);

    public LinkPreview {
        title = truncate(title, 500);
        description = truncate(description, 1000);
        imageUrl = imageUrl != null && imageUrl.length() > LinkUrl.MAX_LENGTH ? null : blankToNull(imageUrl);
        siteName = truncate(siteName, 200);
    }

    public boolean isStale(Instant now) {
        return fetchedAt.plus(TIME_TO_LIVE).isBefore(now);
    }

    private static String truncate(String value, int max) {
        String v = blankToNull(value);
        return v != null && v.length() > max ? v.substring(0, max) : v;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
