package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.GetLinkUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetLinkController {

    private final GetLinkUseCase getLinkUseCase;

    GetLinkController(GetLinkUseCase getLinkUseCase) {
        this.getLinkUseCase = getLinkUseCase;
    }

    @GetMapping("/api/v1/links/{linkId}")
    LinkResponse getLink(@CurrentUser AuthUser user, @PathVariable long linkId) {
        return LinkResponse.from(getLinkUseCase.getLink(user.userId(), linkId));
    }
}
