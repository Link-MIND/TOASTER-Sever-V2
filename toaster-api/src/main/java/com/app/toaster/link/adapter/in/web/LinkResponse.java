package com.app.toaster.link.adapter.in.web;

import com.app.toaster.link.application.port.in.LinkView;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkPreview;
import java.time.Instant;
import java.util.List;

record LinkResponse(
        long id,
        String url,
        String title,
        boolean read,
        List<Long> collectionIds,
        Instant createdAt,
        Instant updatedAt,
        Preview preview
) {

    static LinkResponse from(LinkView view) {
        Link link = view.link();
        LinkPreview p = view.preview();
        return new LinkResponse(
                link.id(), link.url().value(), view.displayTitle(), link.isRead(),
                link.collectionIds().stream().sorted().toList(),
                link.createdAt(), link.updatedAt(),
                p == null ? null : new Preview(p.title(), p.description(), p.imageUrl(), p.siteName(), p.frameable()));
    }

    record Preview(String title, String description, String imageUrl, String siteName, boolean frameable) {
    }
}
