package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.PurgeOldToastAlertsUseCase;
import com.app.toaster.share.application.port.out.ToastAlertPort;
import java.time.Clock;
import java.time.Duration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 탈 토스트 알림 발송 기록(중복 발송 방지용)은 burns_at 이 30일 지나면 지운다.
 * 알림은 burns_at 앞뒤 24시간 안에만 나가므로 그 뒤의 기록은 다시 쓰이지 않는다.
 */
@Service
class PurgeOldToastAlertsService implements PurgeOldToastAlertsUseCase {

    static final Duration RETENTION = Duration.ofDays(30);

    private final ToastAlertPort toastAlertPort;
    private final Clock clock;

    PurgeOldToastAlertsService(ToastAlertPort toastAlertPort, Clock clock) {
        this.toastAlertPort = toastAlertPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public int purgeOld() {
        return toastAlertPort.deleteBurnedBefore(clock.instant().minus(RETENTION));
    }
}
