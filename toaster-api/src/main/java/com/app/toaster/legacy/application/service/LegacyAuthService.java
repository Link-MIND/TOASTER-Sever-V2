package com.app.toaster.legacy.application.service;

import com.app.toaster.common.crypto.Sha256;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.identity.application.port.in.GetMyProfileUseCase;
import com.app.toaster.identity.application.port.in.ReissueTokenUseCase;
import com.app.toaster.identity.application.port.in.SignInCommand;
import com.app.toaster.identity.application.port.in.SignInResult;
import com.app.toaster.identity.application.port.in.SignInUseCase;
import com.app.toaster.identity.application.port.in.SignInVerifiedUserUseCase;
import com.app.toaster.identity.application.port.in.SignOutUseCase;
import com.app.toaster.identity.application.port.in.TokenPair;
import com.app.toaster.identity.application.port.in.WithdrawUseCase;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.Platform;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.legacy.application.port.in.LegacyAuthUseCase;
import com.app.toaster.legacy.application.port.out.AccessTokenPort;
import com.app.toaster.legacy.application.port.out.LegacyAccountPort;
import com.app.toaster.legacy.application.port.out.LegacyTokenPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class LegacyAuthService implements LegacyAuthUseCase {

    static final String ANDROID = "ANDROID";
    /** 레거시 토큰을 바꿔 줄 때의 기기. 구 앱은 기기 정보를 보내지 않는다 */
    static final String LEGACY_DEVICE_KEY = "android-legacy";
    /**
     * 구 앱은 401 이 나면 요청마다 따로 재발급한다. v2 는 refresh token 을 쓸 때마다 회전시키므로
     * 같은 토큰으로 잠깐 사이에 다시 오면 처음 결과를 그대로 준다 (안 그러면 두 번째가 실패해 로그아웃된다).
     */
    private static final Duration REISSUE_GRACE = Duration.ofSeconds(30);

    private final SignInUseCase signInUseCase;
    private final SignInVerifiedUserUseCase signInVerifiedUserUseCase;
    private final ReissueTokenUseCase reissueTokenUseCase;
    private final SignOutUseCase signOutUseCase;
    private final WithdrawUseCase withdrawUseCase;
    private final GetMyProfileUseCase getMyProfileUseCase;
    private final LegacyTokenPort legacyTokenPort;
    private final AccessTokenPort accessTokenPort;
    private final LegacyAccountPort legacyAccountPort;
    private final TransactionTemplate transaction;
    private final Clock clock;
    private final LegacyProperties.DefaultImages defaultImages;
    private final Map<String, Reissued> recentReissues = new ConcurrentHashMap<>();

    LegacyAuthService(SignInUseCase signInUseCase, SignInVerifiedUserUseCase signInVerifiedUserUseCase,
                      ReissueTokenUseCase reissueTokenUseCase, SignOutUseCase signOutUseCase,
                      WithdrawUseCase withdrawUseCase, GetMyProfileUseCase getMyProfileUseCase,
                      LegacyTokenPort legacyTokenPort, LegacyAccountPort legacyAccountPort,
                      TransactionTemplate transaction, Clock clock, LegacyProperties properties,
                      AccessTokenPort accessTokenPort) {
        this.signInUseCase = signInUseCase;
        this.signInVerifiedUserUseCase = signInVerifiedUserUseCase;
        this.reissueTokenUseCase = reissueTokenUseCase;
        this.signOutUseCase = signOutUseCase;
        this.withdrawUseCase = withdrawUseCase;
        this.getMyProfileUseCase = getMyProfileUseCase;
        this.legacyTokenPort = legacyTokenPort;
        this.legacyAccountPort = legacyAccountPort;
        this.transaction = transaction;
        this.clock = clock;
        this.defaultImages = properties.defaultImages();
        this.accessTokenPort = accessTokenPort;
    }

    @Override
    public TokenHealth checkTokenHealth(String accessToken) {
        if (!accessTokenPort.isValid(accessToken)) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
        return new TokenHealth(true);
    }

    @Override
    public SignIn signIn(String socialToken, String socialType, String fcmToken) {
        if (socialToken == null || socialToken.isBlank()) {
            throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
        }
        SocialProvider provider = provider(socialType);
        String pushToken = fcmToken == null || fcmToken.isBlank() ? null : fcmToken.strip();
        SignInResult result = signInUseCase.signIn(new SignInCommand(
                provider, new SocialCredential.Token(socialToken.strip()), deviceKey(pushToken), Platform.ANDROID, pushToken));
        String profile = getMyProfileUseCase.getMyProfile(result.userId()).profileImageUrl();
        return new SignIn(result.userId(), result.tokens().accessToken(), result.tokens().refreshToken(),
                pushToken == null ? "" : pushToken, !result.newUser(), false, defaultImages.profileOr(profile));
    }

    @Override
    public Tokens reissue(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException(IdentityErrorCode.INVALID_REFRESH_TOKEN);
        }
        String token = refreshToken.strip();
        Instant now = Instant.now(clock);
        recentReissues.values().removeIf(r -> r.issuedAt().plus(REISSUE_GRACE).isBefore(now));
        // compute 는 같은 키에 대해 한 번에 하나만 실행되므로 동시에 온 재발급이 한 번으로 합쳐진다
        Reissued reissued = recentReissues.compute(Sha256.hex(token), (hash, previous) ->
                previous != null && !previous.issuedAt().plus(REISSUE_GRACE).isBefore(now)
                        ? previous
                        : new Reissued(exchange(token, hash), now));
        return new Tokens(reissued.tokens().accessToken(), reissued.tokens().refreshToken());
    }

    private TokenPair exchange(String token, String hash) {
        OptionalLong legacyUserId = legacyTokenPort.verifyAndroidToken(token);
        if (legacyUserId.isEmpty()) {
            return reissueTokenUseCase.reissue(token);
        }
        long legacyId = legacyUserId.getAsLong();
        return transaction.execute(status -> {
            long userId = legacyAccountPort.findUserId(ANDROID, legacyId)
                    .orElseThrow(() -> new BusinessException(IdentityErrorCode.INVALID_REFRESH_TOKEN));
            // 레거시처럼 마지막으로 발급된 refresh token 만, 그리고 한 번만 바꿔 준다 (로그아웃했던 토큰은 이관 때 해시가 없다)
            if (!legacyAccountPort.consumeRefreshToken(ANDROID, legacyId, hash)) {
                throw new BusinessException(IdentityErrorCode.INVALID_REFRESH_TOKEN);
            }
            return signInVerifiedUserUseCase.signIn(userId, LEGACY_DEVICE_KEY, Platform.ANDROID);
        });
    }

    @Override
    public void signOut(long userId, long deviceId) {
        signOutUseCase.signOut(userId, deviceId);
    }

    @Override
    public void withdraw(long userId) {
        withdrawUseCase.withdraw(userId);
    }

    private static SocialProvider provider(String socialType) {
        try {
            return SocialProvider.valueOf(socialType == null ? "" : socialType.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
    }

    /**
     * 구 앱은 기기 id 를 보내지 않는다. 푸시 토큰은 설치마다 달라서 기기 구분에 쓰고, 없으면 레거시 기기 하나로 묶는다.
     */
    private static String deviceKey(String pushToken) {
        return pushToken == null ? LEGACY_DEVICE_KEY : "android-" + Sha256.hex(pushToken).substring(0, 40);
    }

    private record Reissued(TokenPair tokens, Instant issuedAt) {
    }
}
