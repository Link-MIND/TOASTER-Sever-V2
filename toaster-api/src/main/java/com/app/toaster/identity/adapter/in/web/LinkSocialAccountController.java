package com.app.toaster.identity.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.identity.application.port.in.LinkSocialAccountUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 앱: 지금 계정(주로 게스트)에 소셜 계정 연결. 로그인과 같은 소셜 토큰(카카오 access token / Apple identity token).
 * 409 SOCIAL_ACCOUNT_IN_USE 면 그 소셜 계정은 이미 다른 토스터 계정이다 → "그 계정으로 로그인" 안내 (게스트 데이터는 옮겨지지 않는다).
 */
@RestController
class LinkSocialAccountController {

    private final LinkSocialAccountUseCase linkSocialAccountUseCase;

    LinkSocialAccountController(LinkSocialAccountUseCase linkSocialAccountUseCase) {
        this.linkSocialAccountUseCase = linkSocialAccountUseCase;
    }

    @PostMapping("/api/v1/auth/link")
    MyProfile link(@CurrentUser AuthUser user, @Valid @RequestBody LinkRequest request) {
        return linkSocialAccountUseCase.link(user.userId(), request.provider(), new SocialCredential.Token(request.socialToken()));
    }

    record LinkRequest(@NotNull SocialProvider provider, @NotBlank String socialToken) {
    }
}
