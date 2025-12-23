package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.identity.application.port.in.SignInCommand;
import com.app.toaster.identity.application.port.in.SignInResult;
import com.app.toaster.identity.application.port.in.SignInUseCase;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 웹 로그인. access token 만 body 로 주고 refresh token 은 httpOnly 쿠키로 심는다.
 * Kakao 는 인가 코드(code + redirectUri), Apple 은 Sign in with Apple JS 가 준 idToken.
 */
@RestController
class WebSignInController {

    private final SignInUseCase signInUseCase;
    private final WebSession webSession;

    WebSignInController(SignInUseCase signInUseCase, WebSession webSession) {
        this.signInUseCase = signInUseCase;
        this.webSession = webSession;
    }

    @PostMapping("/api/v1/auth/web/sign-in")
    ResponseEntity<WebSignInResponse> signIn(@Valid @RequestBody WebSignInRequest request, HttpServletRequest http) {
        webSession.requireAllowedOrigin(http);
        SignInResult result = signInUseCase.signIn(new SignInCommand(
                request.provider(), credential(request), request.deviceKey(), Platform.WEB, null));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, webSession.refreshCookie(result.tokens().refreshToken()))
                .body(new WebSignInResponse(result.tokens().accessToken(), result.newUser()));
    }

    private static SocialCredential credential(WebSignInRequest request) {
        if (request.code() != null && request.redirectUri() != null) {
            return new SocialCredential.AuthorizationCode(request.code(), request.redirectUri());
        }
        if (request.idToken() != null) {
            return new SocialCredential.Token(request.idToken());
        }
        throw new BusinessException(CommonErrorCode.INVALID_INPUT);
    }

    record WebSignInRequest(
            @NotNull SocialProvider provider,
            String code,
            String redirectUri,
            String idToken,
            @NotBlank @Size(max = 64) String deviceKey
    ) {
    }

    record WebSignInResponse(String accessToken, boolean newUser) {
    }
}
