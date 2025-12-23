package com.app.toaster.share.application.port.in;

public interface PurgeOldToastAlertsUseCase {

    /**
     * @return 지운 발송 기록 수
     */
    int purgeOld();
}
