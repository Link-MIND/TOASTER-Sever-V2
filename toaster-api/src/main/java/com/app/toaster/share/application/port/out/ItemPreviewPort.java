package com.app.toaster.share.application.port.out;

import java.util.Map;
import java.util.Set;

public interface ItemPreviewPort {

    Map<String, ItemPreview> findByUrlHashes(Set<String> urlHashes);

    /**
     * 커밋 후 비동기로 미리보기를 가져오게 한다.
     */
    void requestRefresh(String url);

    record ItemPreview(String title, String description, String imageUrl, String siteName, boolean frameable) {
    }
}
