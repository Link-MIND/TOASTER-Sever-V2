package com.app.toaster.share.adapter.out.link;

import com.app.toaster.link.LinkPreviewApi;
import com.app.toaster.share.application.port.out.ItemPreviewPort;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * link 모듈의 URL 미리보기 캐시를 재사용한다 (같은 URL 은 개인 링크와 공용 아이템이 같은 미리보기를 쓴다).
 */
@Component
class LinkPreviewAdapter implements ItemPreviewPort {

    private final LinkPreviewApi linkPreviewApi;

    LinkPreviewAdapter(LinkPreviewApi linkPreviewApi) {
        this.linkPreviewApi = linkPreviewApi;
    }

    @Override
    public Map<String, ItemPreview> findByUrlHashes(Set<String> urlHashes) {
        if (urlHashes.isEmpty()) {
            return Map.of();
        }
        return linkPreviewApi.findByUrlHashes(urlHashes).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> {
                    var p = e.getValue();
                    return new ItemPreview(p.title(), p.description(), p.imageUrl(), p.siteName(), p.frameable());
                }));
    }

    @Override
    public void requestRefresh(String url) {
        linkPreviewApi.requestRefresh(url);
    }
}
