package com.app.toaster.legacy.application.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param androidJwtSecret 구 Android 서버(infra-test)의 jwt.secret. 비우면 레거시 토큰을 받지 않고 구 앱 사용자가 카카오로 다시 로그인한다
 * @param notice           구 앱 홈의 "이주의 추천 사이트"·"이주의 링크" 카드로 띄울 웹 이전 안내
 */
@ConfigurationProperties("toaster.legacy")
public record LegacyProperties(String androidJwtSecret, Notice notice) {

    public LegacyProperties {
        androidJwtSecret = androidJwtSecret == null ? "" : androidJwtSecret.strip();
        notice = notice == null ? new Notice(null, null, null) : notice;
    }

    /**
     * @param title    카드 제목 (구 앱은 두 줄까지 보여준다)
     * @param imageUrl https 이미지. 비우면 이미지 없이 뜬다
     * @param linkUrl  카드를 누르면 구 앱 안 웹뷰로 열 주소 (웹의 이전 안내 페이지). 비우면 카드를 띄우지 않는다
     */
    public record Notice(String title, String imageUrl, String linkUrl) {

        public Notice {
            title = title == null || title.isBlank() ? "토스터가 웹으로 이사했어요" : title.strip();
            imageUrl = imageUrl == null ? "" : imageUrl.strip();
            linkUrl = linkUrl == null ? "" : linkUrl.strip();
        }

        boolean enabled() {
            return !linkUrl.isEmpty();
        }

        String imageUrlOrNull() {
            return imageUrl.isEmpty() ? null : imageUrl;
        }
    }
}
