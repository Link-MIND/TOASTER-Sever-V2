package com.app.toaster.link.adapter.in.event;

import com.app.toaster.link.application.port.in.RefreshLinkPreviewUseCase;
import com.app.toaster.link.domain.LinkSaved;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * 링크 저장 트랜잭션이 커밋된 뒤 비동기(가상 스레드)로 미리보기를 가져온다.
 * 저장 API 응답이 외부 사이트 속도에 묶이지 않는다.
 */
@Component
class LinkSavedListener {

    private final RefreshLinkPreviewUseCase refreshLinkPreviewUseCase;

    LinkSavedListener(RefreshLinkPreviewUseCase refreshLinkPreviewUseCase) {
        this.refreshLinkPreviewUseCase = refreshLinkPreviewUseCase;
    }

    @ApplicationModuleListener
    void on(LinkSaved event) {
        refreshLinkPreviewUseCase.refresh(event.url());
    }
}
