package com.app.toaster.push.application.port.out;

import java.util.List;
import java.util.Set;

public interface PushTargetPort {

    List<Target> findTargets(Set<Long> userIds);

    void forget(String pushToken);

    /**
     * @param platform IOS / ANDROID / MACOS
     */
    record Target(long userId, String pushToken, String platform) {
    }
}
