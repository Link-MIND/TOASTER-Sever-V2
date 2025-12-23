package com.app.toaster.link.adapter.out.preview;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JsoupLinkPreviewFetcherTest {

    @Test
    void frameableWithoutRestrictions() {
        assertThat(JsoupLinkPreviewFetcher.isFrameable(null, null)).isTrue();
        assertThat(JsoupLinkPreviewFetcher.isFrameable(null, "default-src 'self'")).isTrue();
        assertThat(JsoupLinkPreviewFetcher.isFrameable(null, "frame-ancestors *")).isTrue();
    }

    @Test
    void notFrameableWhenSiteForbidsIt() {
        assertThat(JsoupLinkPreviewFetcher.isFrameable("DENY", null)).isFalse();
        assertThat(JsoupLinkPreviewFetcher.isFrameable("SAMEORIGIN", null)).isFalse();
        assertThat(JsoupLinkPreviewFetcher.isFrameable(null, "default-src 'self'; frame-ancestors 'none'")).isFalse();
        assertThat(JsoupLinkPreviewFetcher.isFrameable(null, "frame-ancestors 'self' https://a.com")).isFalse();
    }
}
