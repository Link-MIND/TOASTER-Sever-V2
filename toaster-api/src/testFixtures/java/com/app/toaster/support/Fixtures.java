package com.app.toaster.support;

import com.app.toaster.collection.domain.Collection;
import com.app.toaster.share.application.port.in.SharedCollectionSummary;
import com.app.toaster.share.application.port.in.SharedItemView;
import com.app.toaster.share.application.port.out.ItemPreviewPort.ItemPreview;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedCollection;
import com.app.toaster.share.domain.SharedItem;
import com.app.toaster.link.application.port.in.LinkView;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkPreview;
import com.app.toaster.common.url.LinkUrl;
import java.time.Instant;
import java.util.Set;

public final class Fixtures {

    public static final Instant NOW = Instant.parse("2026-10-29T00:00:00Z");

    private Fixtures() {
    }

    public static Link link(long id, String url, Set<Long> collectionIds) {
        return new Link(id, AuthRequests.USER_ID, new LinkUrl(url), null, collectionIds, null, NOW, NOW, null);
    }

    public static LinkView linkView(long id, String url) {
        Link link = link(id, url, Set.of(3L, 2L));
        return new LinkView(link, new LinkPreview(link.url().hash(), "OG 제목", "설명", "https://img/x.png", "Site", true, NOW));
    }

    public static Collection collection(long id, String title, int sortOrder) {
        return new Collection(id, AuthRequests.USER_ID, title, sortOrder, null, NOW, NOW, null);
    }

    public static SharedCollectionSummary sharedCollection(long id, String title, MemberRole myRole) {
        return new SharedCollectionSummary(
                new SharedCollection(id, AuthRequests.USER_ID, title, NOW, NOW, null), myRole, 3);
    }

    public static SharedItemView sharedItemView(long id, String url, boolean burnt) {
        SharedItem item = new SharedItem(id, 5L, new LinkUrl(url), null, 2L, NOW, NOW.plus(SharedItem.BURN_AFTER),
                null, NOW, null);
        return new SharedItemView(item, new ItemPreview("OG 제목", null, "https://img/x.png", null, false),
                "토토", 2, true, burnt);
    }
}
