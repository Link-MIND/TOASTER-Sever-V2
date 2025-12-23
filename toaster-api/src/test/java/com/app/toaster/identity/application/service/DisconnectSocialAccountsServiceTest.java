package com.app.toaster.identity.application.service;

import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.app.toaster.identity.application.port.out.DisconnectSocialAccountPort;
import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialProvider;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class DisconnectSocialAccountsServiceTest {

    private final DisconnectSocialAccountPort port = mock(DisconnectSocialAccountPort.class);
    private final DisconnectSocialAccountsService service = new DisconnectSocialAccountsService(port);

    @Test
    void oneFailureDoesNotStopTheOthers() {
        SocialAccount kakao = new SocialAccount(1L, 7L, SocialProvider.KAKAO, "k-1", Instant.EPOCH);
        SocialAccount apple = new SocialAccount(2L, 7L, SocialProvider.APPLE, "a-1", Instant.EPOCH);
        willThrow(new IllegalStateException("kakao down")).given(port).disconnect(SocialProvider.KAKAO, "k-1");

        service.disconnect(List.of(kakao, apple));   // 예외를 던지지 않는다

        verify(port).disconnect(SocialProvider.APPLE, "a-1");
    }
}
