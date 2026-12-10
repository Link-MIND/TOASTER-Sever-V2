package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.SignOutUseCase;
import com.app.toaster.identity.application.port.out.DevicePort;
import com.app.toaster.identity.application.port.out.SessionPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 현재 기기만 로그아웃한다. 기기를 지워서 해당 기기로 더 이상 푸시가 가지 않게 한다.
 */
@Service
class SignOutService implements SignOutUseCase {

    private final SessionPort sessionPort;
    private final DevicePort devicePort;

    SignOutService(SessionPort sessionPort, DevicePort devicePort) {
        this.sessionPort = sessionPort;
        this.devicePort = devicePort;
    }

    @Override
    @Transactional
    public void signOut(long userId, long deviceId) {
        sessionPort.deleteByDeviceId(deviceId);
        devicePort.deleteById(deviceId);
    }
}
