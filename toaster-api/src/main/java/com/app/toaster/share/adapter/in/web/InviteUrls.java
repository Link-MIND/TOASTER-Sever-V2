package com.app.toaster.share.adapter.in.web;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(ShareProperties.class)
class InviteUrls {

    private final ShareProperties properties;

    InviteUrls(ShareProperties properties) {
        this.properties = properties;
    }

    String of(String token) {
        String base = properties.inviteBaseUrl();
        return base.endsWith("/") ? base + token : base + "/" + token;
    }
}
