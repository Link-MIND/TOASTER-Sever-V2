package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.LinkSocialAccountUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 웹: 지금 계정(주로 게스트)에 소셜 계정 연결. 웹 로그인과 같은 자격 증명 (카카오 인가 코드 + redirectUri, Apple idToken).
 */
@RestController
class WebLinkSocialAccountController {

    private final LinkSocialAccountUseCase linkSocialAccountUseCase;

    WebLinkSocialAccountController(LinkSocialAccountUseCase linkSocialAccountUseCase) {
        this.linkSocialAccountUseCase = linkSocialAccountUseCase;
    }

    @PostMapping("/api/v1/auth/web/link")
    MyProfile link(@CurrentUser AuthUser user, @Valid @RequestBody WebLinkRequest request) {
        return linkSocialAccountUseCase.link(user.userId(), request.provider(), credential(request));
    }

    private static SocialCredential credential(WebLinkRequest request) {
        if (request.code() != null && request.redirectUri() != null) {
            return new SocialCredential.AuthorizationCode(request.code(), request.redirectUri());
        }
        if (request.idToken() != null) {
            return new SocialCredential.Token(request.idToken());
        }
        throw new BusinessException(CommonErrorCode.INVALID_INPUT);
    }

    record WebLinkRequest(@NotNull SocialProvider provider, String code, String redirectUri, String idToken) {
    }
}
