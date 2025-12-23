package com.app.toaster.push.adapter.out.fcm;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param projectId       Firebase 프로젝트 id
 * @param credentialsJson 서비스 계정 키 JSON 을 Base64 로 인코딩한 값. 둘 중 하나라도 비면 보내지 않고 로그만 남긴다
 */
@ConfigurationProperties("toaster.push.fcm")
public record FcmProperties(String projectId, String credentialsJson) {

    public FcmProperties {
        projectId = projectId == null ? "" : projectId.strip();
        credentialsJson = credentialsJson == null ? "" : credentialsJson.strip();
    }

    boolean configured() {
        return !projectId.isEmpty() && !credentialsJson.isEmpty();
    }
}
