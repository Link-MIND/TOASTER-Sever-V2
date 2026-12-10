package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.identity.application.port.in.SignInCommand;
import com.app.toaster.identity.application.port.in.SignInResult;
import com.app.toaster.identity.application.port.in.SignInUseCase;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 앱(iOS / Android / macOS) 로그인. 토큰을 응답 body 로 준다. 웹은 {@link WebSignInController}.
 */
@RestController
class SignInController {

    private final SignInUseCase signInUseCase;

    SignInController(SignInUseCase signInUseCase) {
        this.signInUseCase = signInUseCase;
    }

    @PostMapping("/api/v1/auth/sign-in")
    SignInResponse signIn(@Valid @RequestBody SignInRequest request) {
        SignInResult result = signInUseCase.signIn(new SignInCommand(
                request.provider(), new SocialCredential.Token(request.socialToken()), request.deviceKey(),
                request.platform(), request.pushToken()));
        return new SignInResponse(result.tokens().accessToken(), result.tokens().refreshToken(), result.newUser());
    }

    record SignInRequest(
            @NotNull SocialProvider provider,
            @NotBlank String socialToken,
            @NotBlank @Size(max = 64) String deviceKey,
            @NotNull Platform platform,
            @Size(max = 512) String pushToken
    ) {
    }

    record SignInResponse(String accessToken, String refreshToken, boolean newUser) {
    }
}
