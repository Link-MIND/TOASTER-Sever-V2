package com.app.toaster.share.application.port.in;

import java.util.List;

public interface GetMySharedCollectionsUseCase {

    /**
     * 내가 멤버인 공용 컬렉션 (최근 바뀐 순).
     */
    List<SharedCollectionSummary> getMine(long userId);
}
