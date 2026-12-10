package com.app.toaster.share.application.port.in;

import java.util.List;

public interface GetSharedItemsUseCase {

    /**
     * @param burnt false 면 살아있는 토스트, true 면 탄 토스트 보관함
     */
    SharedItemPage getItems(long userId, long collectionId, Long cursor, int size, boolean burnt);

    record SharedItemPage(List<SharedItemView> items, Long nextCursor) {
    }
}
