package com.app.toaster.identity.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.UpdateDevicePushUseCase;
import com.app.toaster.identity.application.port.out.DevicePort;
import com.app.toaster.identity.domain.Device;
import com.app.toaster.identity.domain.IdentityErrorCode;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class UpdateDevicePushService implements UpdateDevicePushUseCase {

    private final DevicePort devicePort;
    private final Clock clock;

    UpdateDevicePushService(DevicePort devicePort, Clock clock) {
        this.devicePort = devicePort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void update(long userId, long deviceId, String pushToken, boolean enabled) {
        Device device = devicePort.findById(deviceId)
                .filter(found -> found.userId() == userId)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.INVALID_DEVICE));
        devicePort.save(device.updatePush(pushToken == null ? null : pushToken.strip(), enabled, Instant.now(clock)));
    }
}
