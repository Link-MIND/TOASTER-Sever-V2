package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 전체 / 미분류 / 컬렉션별 링크 수와 안 읽은 수. 클라이언트가 컬렉션 목록과 합쳐서 보여준다.
 */
@RestController
class GetLinkCountsController {

    private final GetLinkCountsUseCase getLinkCountsUseCase;

    GetLinkCountsController(GetLinkCountsUseCase getLinkCountsUseCase) {
        this.getLinkCountsUseCase = getLinkCountsUseCase;
    }

    @GetMapping("/api/v1/links/counts")
    LinkCounts getCounts(@CurrentUser AuthUser user) {
        return getLinkCountsUseCase.getCounts(user.userId());
    }
}
