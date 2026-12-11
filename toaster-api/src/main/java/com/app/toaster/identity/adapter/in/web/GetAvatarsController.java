package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.identity.application.port.in.GetAvatarsUseCase;
import com.app.toaster.identity.application.port.in.GetAvatarsUseCase.AvatarOption;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 고를 수 있는 기본 아바타 목록 (선택 화면 순서) */
@RestController
class GetAvatarsController {

    private final GetAvatarsUseCase getAvatarsUseCase;

    GetAvatarsController(GetAvatarsUseCase getAvatarsUseCase) {
        this.getAvatarsUseCase = getAvatarsUseCase;
    }

    @GetMapping("/api/v1/avatars")
    AvatarsResponse getAvatars() {
        return new AvatarsResponse(getAvatarsUseCase.getAvatars());
    }

    record AvatarsResponse(List<AvatarOption> items) {
    }
}
