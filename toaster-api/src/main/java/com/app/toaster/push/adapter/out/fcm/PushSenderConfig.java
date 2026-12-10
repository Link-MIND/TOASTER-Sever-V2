package com.app.toaster.push.adapter.out.fcm;

import com.app.toaster.push.application.port.out.PushSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * FCM 설정이 있으면 FCM 으로, 없으면(로컬·테스트) 보내지 않고 로그만 남긴다.
 */
@Configuration
class PushSenderConfig {

    private static final Logger log = LoggerFactory.getLogger(PushSenderConfig.class);

    @Bean
    PushSenderPort pushSender(FcmProperties properties, RestClient.Builder restClientBuilder) {
        if (properties.configured()) {
            return new FcmPushSender(restClientBuilder, properties);
        }
        log.warn("toaster.push.fcm 설정이 없어 푸시를 보내지 않고 로그만 남깁니다");
        return message -> {
            log.info("[푸시 생략] {} / {}", message.title(), message.body());
            return PushSenderPort.Result.SENT;
        };
    }
}
