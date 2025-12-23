package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.LinkView;
import com.app.toaster.link.application.port.out.LinkPreviewPort;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkPreview;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * 링크 목록에 미리보기를 한 번의 조회로 붙인다 (N+1 방지).
 */
@Component
class LinkViewAssembler {

    private final LinkPreviewPort linkPreviewPort;

    LinkViewAssembler(LinkPreviewPort linkPreviewPort) {
        this.linkPreviewPort = linkPreviewPort;
    }

    LinkView assemble(Link link) {
        return new LinkView(link, linkPreviewPort.findByUrlHash(link.url().hash()).orElse(null));
    }

    List<LinkView> assemble(List<Link> links) {
        Map<String, LinkPreview> previews = linkPreviewPort.findAllByUrlHashes(
                links.stream().map(link -> link.url().hash()).distinct().toList());
        return links.stream()
                .map(link -> new LinkView(link, previews.get(link.url().hash())))
                .toList();
    }
}
