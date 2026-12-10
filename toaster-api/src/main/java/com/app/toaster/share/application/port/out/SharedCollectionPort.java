package com.app.toaster.share.application.port.out;

import com.app.toaster.share.domain.SharedCollection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SharedCollectionPort {

    Optional<SharedCollection> findActive(long collectionId);

    List<SharedCollection> findAllActiveByIds(Set<Long> collectionIds);

    SharedCollection save(SharedCollection collection);
}
