package com.app.toaster.identity.application.port.out;

import com.app.toaster.identity.domain.Device;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DevicePort {

    Optional<Device> findByUserIdAndDeviceKey(long userId, String deviceKey);

    Optional<Device> findById(long deviceId);

    /**
     * 알림을 켜 두었고 푸시 토큰이 있는 기기들.
     */
    List<Device> findPushTargets(Set<Long> userIds);

    /**
     * 푸시 서버가 더 이상 유효하지 않다고 한 토큰을 지운다 (앱 삭제 등).
     */
    void clearPushToken(String pushToken);

    Device save(Device device);

    void deleteById(long deviceId);

    void deleteAllByUserId(long userId);
}
