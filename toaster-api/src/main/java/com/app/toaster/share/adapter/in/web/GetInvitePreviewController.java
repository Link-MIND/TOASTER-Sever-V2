package com.app.toaster.share.adapter.in.web;

import com.app.toaster.share.application.port.in.GetInvitePreviewUseCase;
import com.app.toaster.share.application.port.in.GetInvitePreviewUseCase.InvitePreview;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 로그인 없이 호출된다. 초대 링크를 연 사람에게 "OO님의 \"여행\" 컬렉션에 초대받았어요" 화면을 보여주는 용도.
 */
@RestController
class GetInvitePreviewController {

    private final GetInvitePreviewUseCase getInvitePreviewUseCase;

    GetInvitePreviewController(GetInvitePreviewUseCase getInvitePreviewUseCase) {
        this.getInvitePreviewUseCase = getInvitePreviewUseCase;
    }

    @GetMapping("/api/v1/invites/{token}")
    InvitePreview preview(@PathVariable String token) {
        return getInvitePreviewUseCase.preview(token);
    }
}
