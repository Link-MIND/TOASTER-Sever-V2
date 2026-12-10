package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.Session;
import java.time.Instant;
import java.util.Optional;

public interface SessionPort {

    Optional<Session> findByRefreshTokenHash(String refreshTokenHash);

    Optional<Session> findByDeviceId(long deviceId);

    Session save(Session session);


    void deleteByDeviceId(long deviceId);

    void deleteAllByUserId(long userId);

    /**
     * 만료된 세션을 지운다 (만료되면 재발급에 쓸 수 없으므로 남길 이유가 없다).
     *
     * @return 지운 수
     */
    int deleteExpired(Instant now);
}
