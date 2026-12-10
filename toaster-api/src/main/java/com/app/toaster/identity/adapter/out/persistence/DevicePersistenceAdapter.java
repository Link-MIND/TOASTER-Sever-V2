package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.application.port.out.DevicePort;
import com.app.toaster.identity.domain.Device;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class DevicePersistenceAdapter implements DevicePort {

    private final DeviceJpaRepository repository;

    DevicePersistenceAdapter(DeviceJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Device> findByUserIdAndDeviceKey(long userId, String deviceKey) {
        return repository.findByUserIdAndDeviceKey(userId, deviceKey).map(DeviceJpaEntity::toDomain);
    }

    @Override
    public Optional<Device> findById(long deviceId) {
        return repository.findById(deviceId).map(DeviceJpaEntity::toDomain);
    }

    @Override
    public List<Device> findPushTargets(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return List.of();
        }
        return repository.findAllByUserIdInAndPushEnabledTrueAndPushTokenIsNotNull(userIds).stream()
                .map(DeviceJpaEntity::toDomain)
                .toList();
    }

    @Override
    public void clearPushToken(String pushToken) {
        repository.clearPushToken(pushToken);
    }

    @Override
    public Device save(Device device) {
        return repository.save(DeviceJpaEntity.from(device)).toDomain();
    }

    @Override
    public void deleteById(long deviceId) {
        repository.deleteByIdNow(deviceId);
    }

    @Override
    public void deleteAllByUserId(long userId) {
        repository.deleteAllByUserId(userId);
    }
}
