package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.PurgeExpiredSessionsUseCase;
import com.app.toaster.identity.application.port.out.SessionPort;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PurgeExpiredSessionsService implements PurgeExpiredSessionsUseCase {

    private final SessionPort sessionPort;
    private final Clock clock;

    PurgeExpiredSessionsService(SessionPort sessionPort, Clock clock) {
        this.sessionPort = sessionPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public int purgeExpired() {
        return sessionPort.deleteExpired(clock.instant());
    }
}
