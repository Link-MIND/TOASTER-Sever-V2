package com.app.toaster.push.adapter.out.fcm;

import com.app.toaster.push.application.port.out.PushSenderPort;
import com.google.auth.oauth2.GoogleCredentials;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * FCM HTTP v1 (projects/{id}/messages:send). 서비스 계정으로 OAuth 토큰을 받아 보낸다.
 */
class FcmPushSender implements PushSenderPort {

    private static final Logger log = LoggerFactory.getLogger(FcmPushSender.class);
    private static final String SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

    private final RestClient restClient;
    private final GoogleCredentials credentials;
    private final String projectId;

    FcmPushSender(RestClient.Builder restClientBuilder, FcmProperties properties) {
        this.restClient = restClientBuilder.baseUrl("https://fcm.googleapis.com").build();
        this.projectId = properties.projectId();
        try {
            byte[] json = Base64.getDecoder().decode(properties.credentialsJson());
            this.credentials = GoogleCredentials.fromStream(new ByteArrayInputStream(json)).createScoped(List.of(SCOPE));
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("toaster.push.fcm.credentials-json 을 읽지 못했습니다 (서비스 계정 JSON 의 Base64)", e);
        }
    }

    @Override
    public Result send(PushMessage message) {
        try {
            restClient.post()
                    .uri("/v1/projects/{projectId}/messages:send", projectId)
                    .header("Authorization", "Bearer " + accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("message", Map.of(
                            "token", message.token(),
                            "notification", Map.of("title", message.title(), "body", message.body()),
                            "data", message.data(),
                            "apns", Map.of("payload", Map.of("aps", Map.of(
                                    "sound", "default",
                                    "thread-id", message.threadId()))))))
                    .retrieve()
                    .toBodilessEntity();
            return Result.SENT;
        } catch (RestClientResponseException e) {
            return isInvalidToken(e) ? Result.INVALID_TOKEN : failed(e);
        } catch (RestClientException | IOException e) {
            return failed(e);
        }
    }

    /**
     * 404 UNREGISTERED: 앱을 지웠거나 토큰이 바뀜. 400 INVALID_ARGUMENT 중 토큰 문제인 것도 같은 취급.
     */
    private static boolean isInvalidToken(RestClientResponseException e) {
        String body = e.getResponseBodyAsString();
        return e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND) || body.contains("UNREGISTERED")
                || (e.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST) && body.contains("registration token"));
    }

    private static Result failed(Exception e) {
        log.warn("FCM 발송 실패: {}", e.getMessage());
        return Result.FAILED;
    }

    private String accessToken() throws IOException {
        synchronized (credentials) {
            credentials.refreshIfExpired();
            return credentials.getAccessToken().getTokenValue();
        }
    }
}
