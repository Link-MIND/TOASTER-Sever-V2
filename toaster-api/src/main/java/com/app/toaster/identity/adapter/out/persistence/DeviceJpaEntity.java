package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.domain.Device;
import com.app.toaster.identity.domain.Platform;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "devices")
class DeviceJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String deviceKey;
    @Enumerated(EnumType.STRING)
    private Platform platform;
    private String pushToken;
    private boolean pushEnabled;
    private Instant lastSeenAt;

    protected DeviceJpaEntity() {
    }

    static DeviceJpaEntity from(Device device) {
        DeviceJpaEntity entity = new DeviceJpaEntity();
        entity.id = device.id();
        entity.userId = device.userId();
        entity.deviceKey = device.deviceKey();
        entity.platform = device.platform();
        entity.pushToken = device.pushToken();
        entity.pushEnabled = device.pushEnabled();
        entity.lastSeenAt = device.lastSeenAt();
        return entity;
    }

    Device toDomain() {
        return new Device(id, userId, deviceKey, platform, pushToken, pushEnabled, lastSeenAt);
    }
}
