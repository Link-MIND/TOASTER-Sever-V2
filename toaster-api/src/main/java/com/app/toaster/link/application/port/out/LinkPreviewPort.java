package com.app.toaster.link.application.port.out;

import com.app.toaster.link.domain.LinkPreview;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface LinkPreviewPort {

    Optional<LinkPreview> findByUrlHash(String urlHash);

    Map<String, LinkPreview> findAllByUrlHashes(Collection<String> urlHashes);

    void save(LinkPreview preview);
}
