package com.app.toaster.link;

import java.util.Map;
import java.util.Set;

/**
 * URL 단위 OG 미리보기 캐시를 다른 모듈(공용 컬렉션 등)에 공개한다.
 * 키는 {@link com.app.toaster.common.url.LinkUrl#hash()}.
 */
public interface LinkPreviewApi {

    Map<String, PreviewSummary> findByUrlHashes(Set<String> urlHashes);

    /**
     * 트랜잭션이 커밋된 뒤 비동기로 미리보기를 가져온다. 반드시 트랜잭션 안에서 호출해야 한다.
     */
    void requestRefresh(String url);

    record PreviewSummary(String title, String description, String imageUrl, String siteName, boolean frameable) {
    }
}
