package com.app.toaster.identity.application.port.in;

public interface PurgeExpiredSessionsUseCase {

    /**
     * @return 지운 세션 수
     */
    int purgeExpired();
}
