package com.app.toaster.link.adapter.in.event;

import com.app.toaster.link.application.port.in.RefreshLinkPreviewUseCase;
import com.app.toaster.link.domain.PreviewRequested;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class PreviewRequestedListener {

    private final RefreshLinkPreviewUseCase refreshLinkPreviewUseCase;

    PreviewRequestedListener(RefreshLinkPreviewUseCase refreshLinkPreviewUseCase) {
        this.refreshLinkPreviewUseCase = refreshLinkPreviewUseCase;
    }

    @ApplicationModuleListener
    void on(PreviewRequested event) {
        refreshLinkPreviewUseCase.refresh(event.url());
    }
}
