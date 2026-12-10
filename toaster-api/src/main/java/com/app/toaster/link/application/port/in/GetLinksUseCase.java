package com.app.toaster.link.application.port.in;

import java.util.List;

public interface GetLinksUseCase {

    LinkPage getLinks(GetLinksQuery query);

    /**
     * @param cursor 이전 페이지의 nextCursor. 첫 페이지는 null
     * @param read   null 이면 전체, true 면 읽은 것만, false 면 안 읽은 것만
     */
    record GetLinksQuery(long ownerId, Long cursor, int size, Boolean read, CollectionFilter collection) {
    }

    sealed interface CollectionFilter {

        /** 컬렉션과 상관없이 전체 */
        record Any() implements CollectionFilter {
        }

        /** 특정 컬렉션에 담긴 링크 */
        record In(long collectionId) implements CollectionFilter {
        }

        /** 어느 컬렉션에도 없는 링크 (미분류) */
        record Unassigned() implements CollectionFilter {
        }
    }

    record LinkPage(List<LinkView> items, Long nextCursor) {
    }
}
