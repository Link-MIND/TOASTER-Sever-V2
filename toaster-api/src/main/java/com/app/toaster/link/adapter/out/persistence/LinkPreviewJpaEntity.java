package com.app.toaster.link.adapter.out.persistence;

import com.app.toaster.link.domain.LinkPreview;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "link_previews")
class LinkPreviewJpaEntity {

    @Id
    private String urlHash;
    private String title;
    private String description;
    private String imageUrl;
    private String siteName;
    private boolean frameable;
    private Instant fetchedAt;

    protected LinkPreviewJpaEntity() {
    }

    static LinkPreviewJpaEntity from(LinkPreview preview) {
        LinkPreviewJpaEntity entity = new LinkPreviewJpaEntity();
        entity.urlHash = preview.urlHash();
        entity.title = preview.title();
        entity.description = preview.description();
        entity.imageUrl = preview.imageUrl();
        entity.siteName = preview.siteName();
        entity.frameable = preview.frameable();
        entity.fetchedAt = preview.fetchedAt();
        return entity;
    }

    String urlHash() {
        return urlHash;
    }

    LinkPreview toDomain() {
        return new LinkPreview(urlHash, title, description, imageUrl, siteName, frameable, fetchedAt);
    }
}
