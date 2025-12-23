package com.app.toaster.legacy.application.port.in;

/**
 * 구 앱의 로그인·재발급·로그아웃·탈퇴 (POST /auth, /auth/token, /auth/sign-out, DELETE /auth/withdraw).
 */
public interface LegacyAuthUseCase {

    /**
     * @param socialToken 카카오 access token / 애플 identity token (구 앱은 Authorization 헤더에 그대로 담는다)
     * @param socialType  KAKAO / APPLE
     * @param fcmToken    기기 푸시 토큰. 설치마다 달라서 기기 구분에도 쓴다
     */
    SignIn signIn(String socialToken, String socialType, String fcmToken);

    /**
     * v2 refresh token 이면 v2 재발급, 구 Android 서버가 발급한 레거시 refresh token 이면 한 번만 v2 토큰으로 바꿔 준다.
     * 같은 토큰으로 동시에 여러 번 와도(구 앱은 401 마다 따로 재발급한다) 같은 결과를 돌려준다.
     */
    Tokens reissue(String refreshToken);

    void signOut(long userId, long deviceId);

    void withdraw(long userId);

    /**
     * @param isRegistered 이미 가입했던 사용자인지 (구 앱은 false 면 온보딩으로 보낸다)
     * @param fcmIsAllowed v2 는 아직 푸시를 보내지 않으므로 항상 false
     * @param profile      프로필 이미지 URL. 없으면 빈 문자열 (구 앱이 null 을 받지 못한다)
     */
    record SignIn(long userId, String accessToken, String refreshToken, String fcmToken,
                  boolean isRegistered, boolean fcmIsAllowed, String profile) {
    }

    record Tokens(String accessToken, String refreshToken) {
    }
}
