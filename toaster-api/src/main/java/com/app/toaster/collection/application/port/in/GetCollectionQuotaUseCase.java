package com.app.toaster.collection.application.port.in;

import com.app.toaster.collection.CollectionApi.Quota;

public interface GetCollectionQuotaUseCase {

    /**
     * 컬렉션을 몇 개까지 만들 수 있는지. 앱은 used >= limit 이면 "광고 보고 5개 더" 를 보여준다.
     */
    Quota getQuota(long ownerId);
}
