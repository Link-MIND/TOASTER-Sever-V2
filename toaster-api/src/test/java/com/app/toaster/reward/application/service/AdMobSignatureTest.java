package com.app.toaster.reward.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AdMobSignatureTest {

    private static final long KEY_ID = 1268887L;

    private final KeyPair keys = keyPair();
    private final AdMobSignature signature =
            new AdMobSignature(keyId -> keyId == KEY_ID ? Optional.of(keys.getPublic()) : Optional.empty());

    /** AdMob 문서의 모양: signature, key_id 가 마지막 두 파라미터이고 서명 대상은 &signature= 앞까지 */
    @Test
    void acceptsQuerySignedLikeAdMob() throws Exception {
        String content = "ad_network=5450213213286189855&ad_unit=1234567890&custom_data=tok%2Babc"
                + "&reward_amount=1&reward_item=reward&timestamp=1507770365237823&transaction_id=tx-1&user_id=42";

        Optional<Map<String, String>> params = signature.verify(content + "&signature=" + sign(content) + "&key_id=" + KEY_ID);

        assertThat(params).isPresent();
        assertThat(params.get()).containsEntry("custom_data", "tok+abc").containsEntry("user_id", "42");
    }

    @Test
    void rejectsTamperedQuery() throws Exception {
        String content = "custom_data=tok&transaction_id=tx-1&user_id=42";
        String forged = "custom_data=tok&transaction_id=tx-1&user_id=43";

        assertThat(signature.verify(forged + "&signature=" + sign(content) + "&key_id=" + KEY_ID)).isEmpty();
    }

    @Test
    void rejectsUnknownKeyAndMissingSignature() throws Exception {
        String content = "custom_data=tok&transaction_id=tx-1&user_id=42";

        assertThat(signature.verify(content + "&signature=" + sign(content) + "&key_id=999")).isEmpty();
        assertThat(signature.verify(content)).isEmpty();
        assertThat(signature.verify(null)).isEmpty();
    }

    private String sign(String content) throws Exception {
        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign(keys.getPrivate());
        signer.update(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signer.sign());
    }

    private static KeyPair keyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
