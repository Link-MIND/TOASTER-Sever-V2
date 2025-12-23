package com.app.toaster.reward.application.service;

import com.app.toaster.reward.application.port.out.AdMobKeyPort;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * AdMob SSV 서명 검증 (https://developers.google.com/admob/ios/ssv).
 * 서명 대상은 쿼리 문자열에서 "&signature=" 앞까지의 원문이고(signature, key_id 는 항상 마지막 두 개),
 * 서명은 ECDSA P-256 / SHA-256 의 DER 를 URL-safe Base64 로 인코딩한 값이다.
 */
@Component
class AdMobSignature {

    private final AdMobKeyPort keyPort;

    AdMobSignature(AdMobKeyPort keyPort) {
        this.keyPort = keyPort;
    }

    /**
     * @return 서명이 맞으면 디코딩한 파라미터, 아니면 empty
     */
    Optional<Map<String, String>> verify(String rawQuery) {
        if (rawQuery == null) {
            return Optional.empty();
        }
        int signatureAt = rawQuery.indexOf("&signature=");
        if (signatureAt < 0) {
            return Optional.empty();
        }
        Map<String, String> params = parse(rawQuery);
        String signature = params.get("signature");
        Optional<PublicKey> key = keyId(params).flatMap(keyPort::find);
        if (signature == null || key.isEmpty()) {
            return Optional.empty();
        }
        try {
            Signature verifier = Signature.getInstance("SHA256withECDSA");
            verifier.initVerify(key.get());
            verifier.update(rawQuery.substring(0, signatureAt).getBytes(StandardCharsets.UTF_8));
            return verifier.verify(Base64.getUrlDecoder().decode(signature)) ? Optional.of(params) : Optional.empty();
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private static Optional<Long> keyId(Map<String, String> params) {
        try {
            return Optional.of(Long.parseLong(params.getOrDefault("key_id", "")));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Map<String, String> parse(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                params.put(decode(pair.substring(0, eq)), decode(pair.substring(eq + 1)));
            }
        }
        return params;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
