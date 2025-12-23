package com.app.toaster.reward.application.port.out;

import java.security.PublicKey;
import java.util.Optional;

/**
 * AdMob 이 SSV 콜백 서명에 쓰는 공개키 (https://www.gstatic.com/admob/reward/verifier-keys.json).
 */
public interface AdMobKeyPort {

    Optional<PublicKey> find(long keyId);
}
