package com.app.toaster.common.time;

import java.time.Clock;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ClockConfig {

    /**
     * DB 컬럼이 DATETIME(6) 이므로 마이크로초 단위로 잘라 저장/비교 시 오차가 없게 한다.
     */
    @Bean
    Clock clock() {
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
    }
}
