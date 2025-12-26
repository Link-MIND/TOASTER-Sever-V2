package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserPort {

    Optional<User> findById(long userId);

    List<User> findAllByIds(Set<Long> userIds);

    User save(User user);

    void deleteById(long userId);

    /**
     * 다시 들어올 방법이 없는 게스트: 소셜 계정도, 살아 있는 세션도 없고 createdBefore 전에 만든 사용자.
     */
    List<Long> findUnreachableGuestIds(Instant createdBefore, int limit);
}
