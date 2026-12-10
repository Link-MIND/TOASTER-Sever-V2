package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.application.port.in.ReissueTokenUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.domain.IdentityErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 웹은 access token 을 메모리에만 두므로, 페이지를 새로 열 때마다 이 API 로 받아간다.
 * refresh token 도 함께 회전되어 쿠키가 갱신된다.
 */
@RestController
class WebReissueTokenController {

    private final ReissueTokenUseCase reissueTokenUseCase;
    private final WebSession webSession;

    WebReissueTokenController(ReissueTokenUseCase reissueTokenUseCase, WebSession webSession) {
        this.reissueTokenUseCase = reissueTokenUseCase;
        this.webSession = webSession;
    }

    @PostMapping("/api/v1/auth/web/reissue")
    ResponseEntity<WebAccessTokenResponse> reissue(
            @CookieValue(name = WebSession.COOKIE_NAME, required = false) String refreshToken,
            HttpServletRequest http) {
        webSession.requireAllowedOrigin(http);
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException(IdentityErrorCode.INVALID_REFRESH_TOKEN);
        }
        TokenPair tokens = reissueTokenUseCase.reissue(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, webSession.refreshCookie(tokens.refreshToken()))
                .body(new WebAccessTokenResponse(tokens.accessToken()));
    }

    record WebAccessTokenResponse(String accessToken) {
    }
}
