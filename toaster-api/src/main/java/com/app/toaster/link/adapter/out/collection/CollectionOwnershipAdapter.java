package com.app.toaster.link.adapter.out.collection;

import com.app.toaster.collection.CollectionApi;
import com.app.toaster.link.application.port.out.CollectionOwnershipPort;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * collection 모듈의 공개 API 를 link 의 포트로 감싼다. link 의 application 계층은 collection 모듈을 모른다.
 */
@Component
class CollectionOwnershipAdapter implements CollectionOwnershipPort {

    private final CollectionApi collectionApi;

    CollectionOwnershipAdapter(CollectionApi collectionApi) {
        this.collectionApi = collectionApi;
    }

    @Override
    public boolean ownsAll(long ownerId, Set<Long> collectionIds) {
        return collectionIds.isEmpty()
                || collectionApi.findOwnedActiveIds(ownerId, collectionIds).size() == collectionIds.size();
    }
}
