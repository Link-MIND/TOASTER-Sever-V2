package com.app.toaster.identity.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface DeviceJpaRepository extends JpaRepository<DeviceJpaEntity, Long> {

    Optional<DeviceJpaEntity> findByUserIdAndDeviceKey(Long userId, String deviceKey);

    @Modifying
    @Query("delete from DeviceJpaEntity d where d.id = :deviceId")
    void deleteByIdNow(Long deviceId);

    @Modifying
    @Query("delete from DeviceJpaEntity d where d.userId = :userId")
    void deleteAllByUserId(Long userId);

    List<DeviceJpaEntity> findAllByUserIdInAndPushEnabledTrueAndPushTokenIsNotNull(Collection<Long> userIds);

    @Modifying
    @Query("update DeviceJpaEntity d set d.pushToken = null where d.pushToken = :pushToken")
    void clearPushToken(String pushToken);
}
