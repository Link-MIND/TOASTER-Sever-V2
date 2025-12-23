package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.SocialAccount;
import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;
import java.util.Optional;

public interface SocialAccountPort {

    Optional<SocialAccount> findByProviderAndSubject(SocialProvider provider, String subject);

    List<SocialAccount> findAllByUserId(long userId);

    SocialAccount save(SocialAccount socialAccount);

    void deleteAllByUserId(long userId);
}
