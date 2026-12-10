package com.app.toaster.link.application.port.in;

import java.util.Set;

/**
 * @param collectionIds 저장하면서 바로 담을 컬렉션. 비어 있으면 미분류
 */
public record SaveLinkCommand(long ownerId, String url, String title, Set<Long> collectionIds) {

    public SaveLinkCommand {
        collectionIds = collectionIds == null ? Set.of() : Set.copyOf(collectionIds);
    }
}
