package com.app.toaster.link.application.service;

import com.app.toaster.link.LinkPreviewApi;
import com.app.toaster.link.application.port.out.LinkPreviewPort;
import com.app.toaster.link.domain.PreviewRequested;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class LinkPreviewApiService implements LinkPreviewApi {

    private final LinkPreviewPort linkPreviewPort;
    private final ApplicationEventPublisher events;

    LinkPreviewApiService(LinkPreviewPort linkPreviewPort, ApplicationEventPublisher events) {
        this.linkPreviewPort = linkPreviewPort;
        this.events = events;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, PreviewSummary> findByUrlHashes(Set<String> urlHashes) {
        return linkPreviewPort.findAllByUrlHashes(urlHashes).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> {
                    var p = e.getValue();
                    return new PreviewSummary(p.title(), p.description(), p.imageUrl(), p.siteName(), p.frameable());
                }));
    }

    @Override
    public void requestRefresh(String url) {
        events.publishEvent(new PreviewRequested(url));
    }
}
