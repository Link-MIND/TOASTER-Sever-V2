package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.ChangeAvatarUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 마이페이지 프로필 이미지 = 기본 아바타 고르기. avatar 는 GET /api/v1/avatars 의 key, null 이면 기본 이미지로 되돌린다.
 */
@RestController
class ChangeAvatarController {

    private final ChangeAvatarUseCase changeAvatarUseCase;

    ChangeAvatarController(ChangeAvatarUseCase changeAvatarUseCase) {
        this.changeAvatarUseCase = changeAvatarUseCase;
    }

    @PatchMapping("/api/v1/users/me/avatar")
    MyProfile change(@CurrentUser AuthUser user, @RequestBody ChangeAvatarRequest request) {
        return changeAvatarUseCase.changeAvatar(user.userId(), request.avatar());
    }

    record ChangeAvatarRequest(String avatar) {
    }
}
