package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.DisconnectSocialAccountsUseCase;
import com.app.toaster.identity.application.port.out.DisconnectSocialAccountPort;
import com.app.toaster.identity.domain.SocialAccount;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
class DisconnectSocialAccountsService implements DisconnectSocialAccountsUseCase {

    private static final Logger log = LoggerFactory.getLogger(DisconnectSocialAccountsService.class);

    private final DisconnectSocialAccountPort disconnectSocialAccountPort;

    DisconnectSocialAccountsService(DisconnectSocialAccountPort disconnectSocialAccountPort) {
        this.disconnectSocialAccountPort = disconnectSocialAccountPort;
    }

    @Override
    public void disconnect(List<SocialAccount> accounts) {
        for (SocialAccount account : accounts) {
            try {
                disconnectSocialAccountPort.disconnect(account.provider(), account.subject());
            } catch (RuntimeException e) {
                // 탈퇴는 이미 커밋됐다. 한 계정이 실패해도 나머지는 계속 끊는다. subject 는 로그에 남기지 않는다.
                log.warn("Failed to disconnect {} account of withdrawn user {}", account.provider(), account.userId(), e);
            }
        }
    }
}
