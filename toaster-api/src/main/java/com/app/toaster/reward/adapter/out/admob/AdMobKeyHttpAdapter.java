package com.app.toaster.reward.adapter.out.admob;

import com.app.toaster.reward.application.port.out.AdMobKeyPort;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * AdMob 공개키를 받아 둔다. 처음 보는 key_id 가 오면 다시 받는다 (AdMob 이 키를 바꾸는 경우). 너무 자주 받지 않게 1분에 한 번까지.
 */
@Component
class AdMobKeyHttpAdapter implements AdMobKeyPort {

    private static final Logger log = LoggerFactory.getLogger(AdMobKeyHttpAdapter.class);
    private static final Duration MIN_REFRESH_INTERVAL = Duration.ofMinutes(1);

    private final RestClient restClient;
    private final String keysUrl;
    private final Clock clock;
    private final Map<Long, PublicKey> keys = new ConcurrentHashMap<>();
    private volatile Instant lastFetchedAt = Instant.EPOCH;

    AdMobKeyHttpAdapter(RestClient.Builder restClientBuilder, Clock clock,
                        @Value("${toaster.reward.admob.keys-url:https://www.gstatic.com/admob/reward/verifier-keys.json}")
                        String keysUrl) {
        this.restClient = restClientBuilder.build();
        this.keysUrl = keysUrl;
        this.clock = clock;
    }

    @Override
    public Optional<PublicKey> find(long keyId) {
        PublicKey key = keys.get(keyId);
        if (key == null && refreshAllowed()) {
            refresh();
            key = keys.get(keyId);
        }
        return Optional.ofNullable(key);
    }

    private synchronized boolean refreshAllowed() {
        Instant now = Instant.now(clock);
        if (now.isBefore(lastFetchedAt.plus(MIN_REFRESH_INTERVAL))) {
            return false;
        }
        lastFetchedAt = now;
        return true;
    }

    private void refresh() {
        try {
            VerifierKeys response = restClient.get().uri(keysUrl).retrieve().body(VerifierKeys.class);
            if (response == null || response.keys() == null) {
                return;
            }
            KeyFactory factory = KeyFactory.getInstance("EC");
            for (VerifierKey k : response.keys()) {
                keys.put(k.keyId(), factory.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(k.base64()))));
            }
        } catch (RestClientException | GeneralSecurityException | IllegalArgumentException e) {
            log.warn("AdMob 공개키를 받지 못했습니다: {}", e.getMessage());
        }
    }

    record VerifierKeys(List<VerifierKey> keys) {
    }

    record VerifierKey(long keyId, String pem, String base64) {
    }
}
