package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.PurgeUnreachableGuestsUseCase;
import com.app.toaster.identity.application.port.in.WithdrawUseCase;
import com.app.toaster.identity.application.port.out.UserPort;
import java.time.Clock;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 게스트 한 명씩 탈퇴 처리한다. 탈퇴와 같은 경로라 다른 모듈의 데이터(링크·컬렉션·공용 컬렉션 멤버 …)도 같은 트랜잭션에서 지워진다.
 * 한 명이 실패해도 나머지는 진행하고, 남은 사람은 다음 날 다시 시도한다.
 */
@Service
class PurgeUnreachableGuestsService implements PurgeUnreachableGuestsUseCase {

    private static final Logger log = LoggerFactory.getLogger(PurgeUnreachableGuestsService.class);
    /** 방금 만들어지는 중인 게스트와 겹치지 않게 */
    private static final Duration MIN_AGE = Duration.ofDays(1);
    /** 하루에 지우는 최대 수 (많으면 다음 날 이어서) */
    private static final int DAILY_LIMIT = 1000;

    private final UserPort userPort;
    private final WithdrawUseCase withdrawUseCase;
    private final Clock clock;

    PurgeUnreachableGuestsService(UserPort userPort, WithdrawUseCase withdrawUseCase, Clock clock) {
        this.userPort = userPort;
        this.withdrawUseCase = withdrawUseCase;
        this.clock = clock;
    }

    @Override
    public int purgeUnreachableGuests() {
        int purged = 0;
        for (long userId : userPort.findUnreachableGuestIds(clock.instant().minus(MIN_AGE), DAILY_LIMIT)) {
            try {
                withdrawUseCase.withdraw(userId);
                purged++;
            } catch (RuntimeException e) {
                log.warn("게스트 정리 실패 userId={}", userId, e);
            }
        }
        return purged;
    }
}
