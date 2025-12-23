package com.app.toaster.link.application.port.out;

import com.app.toaster.common.url.LinkUrl;
import java.util.Optional;

public interface FetchLinkPreviewPort {

    /**
     * 네트워크 오류, HTML 이 아닌 응답, 내부망 주소 등은 모두 empty.
     */
    Optional<FetchedPreview> fetch(LinkUrl url);

    record FetchedPreview(String title, String description, String imageUrl, String siteName, boolean frameable) {
    }
}
