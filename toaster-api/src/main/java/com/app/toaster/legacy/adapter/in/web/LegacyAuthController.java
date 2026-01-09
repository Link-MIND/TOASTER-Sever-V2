package com.app.toaster.legacy.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase.SignIn;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase.TokenHealth;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase.Tokens;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 구 앱(Android·iOS)의 인증. 레거시 리소스(auth) 단위로 한 컨트롤러에 모은다 (legacy 모듈만의 예외, CLAUDE.md 참고).
 */
@RestController
class LegacyAuthController {

    private final LegacyAuthUseCase legacyAuthUseCase;

    LegacyAuthController(LegacyAuthUseCase legacyAuthUseCase) {
        this.legacyAuthUseCase = legacyAuthUseCase;
    }

    /**
     * 구 앱은 소셜 토큰을 Bearer 없이 Authorization 헤더에 그대로 담는다.
     */
    @PostMapping("/auth")
    LegacyResponse<SignIn> signIn(@RequestHeader(value = "Authorization", required = false) String socialToken,
                                  @RequestBody SignInRequest request) {
        return LegacyResponse.ok("로그인 성공",
                legacyAuthUseCase.signIn(socialToken, request.socialType(), request.fcmToken()));
    }

    @PostMapping("/auth/token")
    LegacyResponse<Tokens> reissue(@RequestHeader(value = "refreshToken", required = false) String refreshToken) {
        return LegacyResponse.ok("토큰 재발급 성공", legacyAuthUseCase.reissue(refreshToken));
    }

    /**
     * 구 iOS 앱의 공유 확장이 부른다. access token 을 accessToken 이 아니라 token 헤더에 담는다.
     */
    @PostMapping("/auth/token/health")
    LegacyResponse<TokenHealth> tokenHealth(@RequestHeader(value = "token", required = false) String accessToken) {
        return LegacyResponse.ok("토큰 헬스체크 성공", legacyAuthUseCase.checkTokenHealth(accessToken));
    }

    @PostMapping("/auth/sign-out")
    LegacyResponse<Void> signOut(@CurrentUser AuthUser user) {
        legacyAuthUseCase.signOut(user.userId(), user.deviceId());
        return LegacyResponse.ok("로그아웃 성공");
    }

    @DeleteMapping("/auth/withdraw")
    LegacyResponse<Void> withdraw(@CurrentUser AuthUser user) {
        legacyAuthUseCase.withdraw(user.userId());
        return LegacyResponse.ok("회원 탈퇴가 정상적으로 이루어졌습니다.");
    }

    record SignInRequest(String socialType, String fcmToken) {
    }
}
