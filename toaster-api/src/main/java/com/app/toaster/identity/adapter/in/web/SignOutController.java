package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.SignOutUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SignOutController {

    private final SignOutUseCase signOutUseCase;

    SignOutController(SignOutUseCase signOutUseCase) {
        this.signOutUseCase = signOutUseCase;
    }

    @PostMapping("/api/v1/auth/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void signOut(@CurrentUser AuthUser user) {
        signOutUseCase.signOut(user.userId(), user.deviceId());
    }
}
