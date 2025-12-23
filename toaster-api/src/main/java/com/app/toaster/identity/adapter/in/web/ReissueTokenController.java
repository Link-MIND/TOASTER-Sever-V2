package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.identity.application.port.in.ReissueTokenUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReissueTokenController {

    private final ReissueTokenUseCase reissueTokenUseCase;

    ReissueTokenController(ReissueTokenUseCase reissueTokenUseCase) {
        this.reissueTokenUseCase = reissueTokenUseCase;
    }

    @PostMapping("/api/v1/auth/reissue")
    TokenPair reissue(@Valid @RequestBody ReissueRequest request) {
        return reissueTokenUseCase.reissue(request.refreshToken());
    }

    record ReissueRequest(@NotBlank String refreshToken) {
    }
}
