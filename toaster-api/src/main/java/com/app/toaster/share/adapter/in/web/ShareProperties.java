package com.app.toaster.share.adapter.in.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param inviteBaseUrl 초대 링크 앞부분. 토큰을 붙여 카톡/X 로 보낸다 (예: https://toaster.app/i/).
 *                      이 도메인에 Universal Link / App Link 설정과 OG 태그 랜딩 페이지가 있어야 한다.
 */
@ConfigurationProperties("toaster.share")
record ShareProperties(String inviteBaseUrl) {
}
