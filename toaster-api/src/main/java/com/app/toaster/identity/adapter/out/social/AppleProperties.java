package com.app.toaster.identity.adapter.out.social;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param clientIds identity token 의 aud 로 허용할 값 (iOS 번들 ID, macOS 번들 ID, Services ID)
 */
@ConfigurationProperties("toaster.social.apple")
record AppleProperties(List<String> clientIds) {
}
