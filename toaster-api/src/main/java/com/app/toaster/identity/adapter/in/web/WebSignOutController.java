package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.SignOutUseCase;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 이 브라우저의 세션을 끊고 refresh token 쿠키를 지운다.
 */
@RestController
class WebSignOutController {

    private final SignOutUseCase signOutUseCase;
    private final WebSession webSession;

    WebSignOutController(SignOutUseCase signOutUseCase, WebSession webSession) {
        this.signOutUseCase = signOutUseCase;
        this.webSession = webSession;
    }

    @PostMapping("/api/v1/auth/web/sign-out")
    ResponseEntity<Void> signOut(@CurrentUser AuthUser user, HttpServletRequest http) {
        webSession.requireAllowedOrigin(http);
        signOutUseCase.signOut(user.userId(), user.deviceId());
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, webSession.clearedCookie()).build();
    }
}
