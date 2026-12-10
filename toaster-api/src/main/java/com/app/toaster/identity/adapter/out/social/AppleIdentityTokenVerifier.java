package com.app.toaster.identity.adapter.out.social;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.identity.domain.IdentityErrorCode;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import java.util.List;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

/**
 * Apple identity token(JWT) 을 Apple 공개키(JWKS)로 직접 검증한다. 공개키는 캐시된다.
 */
@Component
class AppleIdentityTokenVerifier {

    private static final String ISSUER = "https://appleid.apple.com";
    private static final String JWK_SET_URI = "https://appleid.apple.com/auth/keys";

    private final NimbusJwtDecoder decoder;

    AppleIdentityTokenVerifier(AppleProperties properties) {
        List<String> clientIds = properties.clientIds();
        this.decoder = NimbusJwtDecoder.withJwkSetUri(JWK_SET_URI)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        this.decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(ISSUER),
                new JwtClaimValidator<List<String>>(JwtClaimNames.AUD,
                        aud -> aud != null && aud.stream().anyMatch(clientIds::contains))));
    }

    SocialIdentity verify(String identityToken) {
        try {
            Jwt jwt = decoder.decode(identityToken);
            return new SocialIdentity(SocialProvider.APPLE, jwt.getSubject(), null);
        } catch (JwtException e) {
            throw new BusinessException(IdentityErrorCode.INVALID_SOCIAL_TOKEN);
        }
    }
}
