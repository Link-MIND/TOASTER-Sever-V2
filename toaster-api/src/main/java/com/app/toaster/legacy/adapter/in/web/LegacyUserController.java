package com.app.toaster.legacy.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.MainPage;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.MyPage;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.PushAllowed;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.Settings;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LegacyUserController {

    private final LegacyUserUseCase legacyUserUseCase;

    LegacyUserController(LegacyUserUseCase legacyUserUseCase) {
        this.legacyUserUseCase = legacyUserUseCase;
    }

    @GetMapping("/user/main")
    LegacyResponse<MainPage> mainPage(@CurrentUser AuthUser user) {
        return LegacyResponse.ok("메인 페이지 유저 정보 조회 성공", legacyUserUseCase.mainPage(user.userId()));
    }

    @GetMapping("/user/my-page")
    LegacyResponse<MyPage> myPage(@CurrentUser AuthUser user) {
        return LegacyResponse.ok("마이 페이지 조회 성공", legacyUserUseCase.myPage(user.userId()));
    }

    @GetMapping("/user/settings")
    LegacyResponse<Settings> settings(@CurrentUser AuthUser user) {
        return LegacyResponse.ok("설정 페이지 조회 성공", legacyUserUseCase.settings(user.userId()));
    }

    @PatchMapping("/user/notification")
    LegacyResponse<PushAllowed> changePush(@CurrentUser AuthUser user, @Valid @RequestBody PushRequest request) {
        return LegacyResponse.ok("푸시알림 수정 성공", legacyUserUseCase.changePushAllowed(user.userId(), request.allowedPush()));
    }

    record PushRequest(@NotNull Boolean allowedPush) {
    }
}
