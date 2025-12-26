package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.identity.application.port.in.SignUpGuestUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.Platform;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 앱: 로그인 없이 시작하기. 토큰을 body 로 준다 (앱은 refresh token 을 키체인에 둔다). 웹은 {@link WebGuestSignUpController}.
 */
@RestController
class GuestSignUpController {

    private final SignUpGuestUseCase signUpGuestUseCase;
    private final GuestSignUpLimiter limiter;

    GuestSignUpController(SignUpGuestUseCase signUpGuestUseCase, GuestSignUpLimiter limiter) {
        this.signUpGuestUseCase = signUpGuestUseCase;
        this.limiter = limiter;
    }

    @PostMapping("/api/v1/auth/guest")
    GuestSignUpResponse signUp(@Valid @RequestBody GuestSignUpRequest request, HttpServletRequest http) {
        limiter.acquire(http);
        TokenPair tokens = signUpGuestUseCase.signUpGuest(request.deviceKey(), request.platform(), request.pushToken());
        return new GuestSignUpResponse(tokens.accessToken(), tokens.refreshToken());
    }

    record GuestSignUpRequest(
            @NotBlank @Size(max = 64) String deviceKey,
            @NotNull Platform platform,
            @Size(max = 512) String pushToken
    ) {
    }

    record GuestSignUpResponse(String accessToken, String refreshToken) {
    }
}
