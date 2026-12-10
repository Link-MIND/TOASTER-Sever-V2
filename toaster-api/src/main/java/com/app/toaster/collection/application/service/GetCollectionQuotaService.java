package com.app.toaster.collection.application.service;

import com.app.toaster.collection.CollectionApi;
import com.app.toaster.collection.CollectionApi.Quota;
import com.app.toaster.collection.application.port.in.GetCollectionQuotaUseCase;
import org.springframework.stereotype.Service;

@Service
class GetCollectionQuotaService implements GetCollectionQuotaUseCase {

    private final CollectionApi collectionApi;

    GetCollectionQuotaService(CollectionApi collectionApi) {
        this.collectionApi = collectionApi;
    }

    @Override
    public Quota getQuota(long ownerId) {
        return collectionApi.quota(ownerId);
    }
}
