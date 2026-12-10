package com.app.toaster.push.adapter.out.identity;

import com.app.toaster.identity.PushTargetApi;
import com.app.toaster.push.application.port.out.PushTargetPort;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class PushTargetAdapter implements PushTargetPort {

    private final PushTargetApi pushTargetApi;

    PushTargetAdapter(PushTargetApi pushTargetApi) {
        this.pushTargetApi = pushTargetApi;
    }

    @Override
    public List<Target> findTargets(Set<Long> userIds) {
        return pushTargetApi.findPushTargets(userIds).stream()
                .map(t -> new Target(t.userId(), t.pushToken(), t.platform()))
                .toList();
    }

    @Override
    public void forget(String pushToken) {
        pushTargetApi.forgetPushToken(pushToken);
    }
}
