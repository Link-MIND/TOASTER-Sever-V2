package com.app.toaster.link.application.port.in;

public interface RefreshLinkPreviewUseCase {

    /**
     * 캐시가 없거나 오래됐을 때만 실제로 가져온다. 실패해도 예외를 던지지 않는다.
     */
    void refresh(String url);
}
