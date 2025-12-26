package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.identity.application.port.in.SignUpGuestUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.Platform;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 웹: 로그인 없이 시작하기. 로그인과 같이 access token 은 body, refresh token 은 httpOnly 쿠키.
 * 게스트는 이 쿠키가 유일한 열쇠라 브라우저 데이터를 지우면 다시 들어올 수 없다 (웹이 "카카오 연결" 을 안내한다).
 */
@RestController
class WebGuestSignUpController {

    private final SignUpGuestUseCase signUpGuestUseCase;
    private final WebSession webSession;
    private final GuestSignUpLimiter limiter;

    WebGuestSignUpController(SignUpGuestUseCase signUpGuestUseCase, WebSession webSession, GuestSignUpLimiter limiter) {
        this.signUpGuestUseCase = signUpGuestUseCase;
        this.webSession = webSession;
        this.limiter = limiter;
    }

    @PostMapping("/api/v1/auth/web/guest")
    ResponseEntity<WebGuestSignUpResponse> signUp(@Valid @RequestBody WebGuestSignUpRequest request, HttpServletRequest http) {
        webSession.requireAllowedOrigin(http);
        limiter.acquire(http);
        TokenPair tokens = signUpGuestUseCase.signUpGuest(request.deviceKey(), Platform.WEB, null);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, webSession.refreshCookie(tokens.refreshToken()))
                .body(new WebGuestSignUpResponse(tokens.accessToken()));
    }

    record WebGuestSignUpRequest(@NotBlank @Size(max = 64) String deviceKey) {
    }

    record WebGuestSignUpResponse(String accessToken) {
    }
}
