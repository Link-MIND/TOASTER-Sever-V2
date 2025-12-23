package com.app.toaster.identity.application.service;

import com.app.toaster.identity.PushTargetApi;
import com.app.toaster.identity.application.port.out.DevicePort;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PushTargetApiService implements PushTargetApi {

    private final DevicePort devicePort;

    PushTargetApiService(DevicePort devicePort) {
        this.devicePort = devicePort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PushTarget> findPushTargets(Set<Long> userIds) {
        return devicePort.findPushTargets(userIds).stream()
                .map(device -> new PushTarget(device.userId(), device.pushToken(), device.platform().name()))
                .toList();
    }

    @Override
    @Transactional
    public void forgetPushToken(String pushToken) {
        devicePort.clearPushToken(pushToken);
    }
}
