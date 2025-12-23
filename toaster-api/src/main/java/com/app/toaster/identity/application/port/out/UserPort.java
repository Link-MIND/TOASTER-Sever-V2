package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.User;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserPort {

    Optional<User> findById(long userId);

    List<User> findAllByIds(Set<Long> userIds);

    User save(User user);

    void deleteById(long userId);
}
