package com.app.toaster.identity.application.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param avatarBaseUrl 기본 아바타 이미지가 있는 웹 주소, 예: https://toasting.site/avatars/ . 뒤에 {key}.png 를 붙인다.
 *                      비우면 이미지 주소를 주지 않는다 (profileImageUrl = null)
 */
@ConfigurationProperties("toaster.identity.profile")
public record ProfileProperties(String avatarBaseUrl) {

    public ProfileProperties {
        avatarBaseUrl = avatarBaseUrl == null || avatarBaseUrl.isBlank() ? ""
                : avatarBaseUrl.strip().endsWith("/") ? avatarBaseUrl.strip() : avatarBaseUrl.strip() + "/";
    }
}
