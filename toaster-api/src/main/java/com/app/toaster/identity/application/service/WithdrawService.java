package com.app.toaster.identity.application.service;

import com.app.toaster.identity.UserWithdrawn;
import com.app.toaster.identity.application.port.in.WithdrawUseCase;
import com.app.toaster.identity.application.port.out.DevicePort;
import com.app.toaster.identity.application.port.out.SessionPort;
import com.app.toaster.identity.application.port.out.SocialAccountPort;
import com.app.toaster.identity.application.port.out.UserPort;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialAccountsRemoved;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class WithdrawService implements WithdrawUseCase {

    private final UserPort userPort;
    private final SocialAccountPort socialAccountPort;
    private final DevicePort devicePort;
    private final SessionPort sessionPort;
    private final ApplicationEventPublisher events;

    WithdrawService(UserPort userPort, SocialAccountPort socialAccountPort, DevicePort devicePort,
                    SessionPort sessionPort, ApplicationEventPublisher events) {
        this.userPort = userPort;
        this.socialAccountPort = socialAccountPort;
        this.devicePort = devicePort;
        this.sessionPort = sessionPort;
        this.events = events;
    }

    @Override
    @Transactional
    public void withdraw(long userId) {
        List<SocialAccount> socialAccounts = socialAccountPort.findAllByUserId(userId);
        sessionPort.deleteAllByUserId(userId);
        devicePort.deleteAllByUserId(userId);
        socialAccountPort.deleteAllByUserId(userId);
        userPort.deleteById(userId);
        // 다른 컨텍스트는 동기 리스너로 같은 트랜잭션 안에서 정리한다 (하나라도 실패하면 탈퇴 전체 롤백).
        events.publishEvent(new UserWithdrawn(userId));
        // 카카오 연결 끊기 등 외부 호출은 커밋된 뒤 비동기로 (SocialAccountsRemovedListener)
        events.publishEvent(new SocialAccountsRemoved(userId, socialAccounts));
    }
}
