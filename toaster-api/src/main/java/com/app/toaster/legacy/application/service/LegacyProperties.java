package com.app.toaster.legacy.application.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param androidJwtSecret 구 Android 서버(infra-test)의 jwt.secret. 비우면 레거시 토큰을 받지 않고 구 앱 사용자가 카카오로 다시 로그인한다
 * @param notice           구 Android 앱 홈의 "이주의 링크" 맨 앞에 띄울 웹 이전 안내
 * @param defaultImages    썸네일·프로필이 없을 때 구 앱에 줄 기본 이미지
 * @param homeImageBaseUrl 홈 카드(추천 사이트·이주의 링크) 이미지가 있는 웹 주소, 예: https://toasting.site/legacy/ . 비우면 이미지 없이
 */
@ConfigurationProperties("toaster.legacy")
public record LegacyProperties(String androidJwtSecret, Notice notice, DefaultImages defaultImages, String homeImageBaseUrl) {

    public LegacyProperties {
        homeImageBaseUrl = homeImageBaseUrl == null || homeImageBaseUrl.isBlank() ? ""
                : homeImageBaseUrl.strip().endsWith("/") ? homeImageBaseUrl.strip() : homeImageBaseUrl.strip() + "/";
        androidJwtSecret = androidJwtSecret == null ? "" : androidJwtSecret.strip();
        notice = notice == null ? new Notice(null, null, null) : notice;
        defaultImages = defaultImages == null ? new DefaultImages(null, null) : defaultImages;
    }

    /**
     * 레거시 서버는 썸네일·프로필이 없으면 S3 의 기본 이미지 주소를 줬다. 구 Android 앱(Coil)은 null 이나 "" 를 받으면
     * 기본 이미지 없이 빈칸으로 그리므로, v2 는 웹에 올린 기본 이미지 주소를 대신 준다 (응답 필드는 그대로, 값만).
     *
     * @param thumbnailUrl 미리보기가 없는 링크의 썸네일. 비우면 예전처럼 null
     * @param profileUrl   프로필 이미지가 없는 사용자. 비우면 예전처럼 ""
     */
    public record DefaultImages(String thumbnailUrl, String profileUrl) {

        public DefaultImages {
            thumbnailUrl = thumbnailUrl == null ? "" : thumbnailUrl.strip();
            profileUrl = profileUrl == null ? "" : profileUrl.strip();
        }

        String thumbnailOr(String url) {
            if (url != null && !url.isBlank()) {
                return url;
            }
            return thumbnailUrl.isEmpty() ? null : thumbnailUrl;
        }

        String profileOr(String url) {
            return url != null && !url.isBlank() ? url : profileUrl;
        }
    }

    /**
     * @param title    카드 제목 (구 앱은 두 줄까지 보여준다)
     * @param imageUrl https 이미지. 비우면 이미지 없이 뜬다
     * @param linkUrl  카드를 누르면 구 앱 안 웹뷰로 열 주소 (웹의 이전 안내 페이지 /moved). 비우면 카드를 띄우지 않는다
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
