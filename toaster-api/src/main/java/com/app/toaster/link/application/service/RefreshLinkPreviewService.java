package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.RefreshLinkPreviewUseCase;
import com.app.toaster.link.application.port.out.FetchLinkPreviewPort;
import com.app.toaster.link.application.port.out.LinkPreviewPort;
import com.app.toaster.link.domain.LinkPreview;
import com.app.toaster.common.url.LinkUrl;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

/**
 * 외부 HTTP 호출이 끼므로 트랜잭션을 잡지 않는다. 저장은 어댑터의 단건 save 로 끝난다.
 */
@Service
class RefreshLinkPreviewService implements RefreshLinkPreviewUseCase {

    private final LinkPreviewPort linkPreviewPort;
    private final FetchLinkPreviewPort fetchLinkPreviewPort;
    private final Clock clock;

    RefreshLinkPreviewService(LinkPreviewPort linkPreviewPort, FetchLinkPreviewPort fetchLinkPreviewPort, Clock clock) {
        this.linkPreviewPort = linkPreviewPort;
        this.fetchLinkPreviewPort = fetchLinkPreviewPort;
        this.clock = clock;
    }

    @Override
    public void refresh(String rawUrl) {
        LinkUrl url = new LinkUrl(rawUrl);
        Instant now = Instant.now(clock);
        boolean fresh = linkPreviewPort.findByUrlHash(url.hash())
                .filter(preview -> !preview.isStale(now))
                .isPresent();
        if (fresh) {
            return;
        }
        fetchLinkPreviewPort.fetch(url).ifPresent(fetched -> linkPreviewPort.save(new LinkPreview(
                url.hash(), fetched.title(), fetched.description(), fetched.imageUrl(), fetched.siteName(),
                fetched.frameable(), now)));
    }
}
