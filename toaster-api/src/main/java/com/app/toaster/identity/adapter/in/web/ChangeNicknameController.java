package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.ChangeNicknameUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 마이페이지 닉네임 변경. 1~10자, 다른 사람과 같아도 된다. 길이·줄바꿈 검사는 도메인(User)이 한다 → 400 INVALID_NICKNAME
 */
@RestController
class ChangeNicknameController {

    private final ChangeNicknameUseCase changeNicknameUseCase;

    ChangeNicknameController(ChangeNicknameUseCase changeNicknameUseCase) {
        this.changeNicknameUseCase = changeNicknameUseCase;
    }

    @PatchMapping("/api/v1/users/me/nickname")
    MyProfile change(@CurrentUser AuthUser user, @Valid @RequestBody ChangeNicknameRequest request) {
        return changeNicknameUseCase.changeNickname(user.userId(), request.nickname());
    }

    record ChangeNicknameRequest(@NotNull String nickname) {
    }
}
