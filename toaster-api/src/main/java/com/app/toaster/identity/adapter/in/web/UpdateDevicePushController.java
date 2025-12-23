package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.UpdateDevicePushUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 이 기기의 푸시 토큰과 알림 켜기/끄기. 기기는 access token 으로 정해진다.
 */
@RestController
class UpdateDevicePushController {

    private final UpdateDevicePushUseCase updateDevicePushUseCase;

    UpdateDevicePushController(UpdateDevicePushUseCase updateDevicePushUseCase) {
        this.updateDevicePushUseCase = updateDevicePushUseCase;
    }

    @PatchMapping("/api/v1/devices/me/push")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(@CurrentUser AuthUser user, @Valid @RequestBody UpdatePushRequest request) {
        updateDevicePushUseCase.update(user.userId(), user.deviceId(), request.pushToken(), request.enabled());
    }

    /**
     * @param pushToken FCM 등록 토큰. 생략하면 지금 토큰을 그대로 둔다
     */
    record UpdatePushRequest(@Size(max = 512) String pushToken, @NotNull Boolean enabled) {
    }
}
