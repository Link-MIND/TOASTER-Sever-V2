package com.app.toaster.link.application.port.in;

public interface SaveLinkUseCase {

    /**
     * 이미 저장된 URL 이면 새로 만들지 않고 기존 링크를 돌려준다 (공유 확장에서 중복 호출돼도 안전).
     * 이때 collectionIds 가 있으면 기존 소속에 더한다.
     */
    LinkView save(SaveLinkCommand command);
}
