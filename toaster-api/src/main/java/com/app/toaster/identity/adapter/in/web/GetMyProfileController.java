package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.GetMyProfileUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetMyProfileController {

    private final GetMyProfileUseCase getMyProfileUseCase;

    GetMyProfileController(GetMyProfileUseCase getMyProfileUseCase) {
        this.getMyProfileUseCase = getMyProfileUseCase;
    }

    @GetMapping("/api/v1/users/me")
    MyProfile getMyProfile(@CurrentUser AuthUser user) {
        return getMyProfileUseCase.getMyProfile(user.userId());
    }
}
