package com.app.toaster.common.url;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LinkUrlTest {

    @Test
    void stripsWhitespaceAndHashesLikeMysqlSha2() {
        LinkUrl url = new LinkUrl("  https://example.com/a  ");

        assertThat(url.value()).isEqualTo("https://example.com/a");
        // SELECT SHA2('https://example.com/a', 256)
        assertThat(url.hash()).isEqualTo("2dce0a4c50441bfccfa9caf4b58c3cba6e06c420505dd829f0436de1aa44baac");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "ftp://example.com", "javascript:alert(1)", "example.com", "https://", "https://exa mple.com"})
    void rejectsNonHttpUrls(String raw) {
        assertThatThrownBy(() -> new LinkUrl(raw))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).errorCode())
                .isEqualTo(CommonErrorCode.INVALID_URL);
    }

    @Test
    void acceptsUnencodedUrlsFromShareSheets() {
        LinkUrl url = new LinkUrl("https://namu.wiki/w/토스터 앱|목록");

        assertThat(url.host()).isEqualTo("namu.wiki");
    }

    @Test
    void hostIgnoresUserInfoPortAndCase() {
        assertThat(new LinkUrl("HTTPS://user:pw@Example.COM:8443/a").host()).isEqualTo("example.com");
        assertThat(new LinkUrl("https://example.com?q=1").host()).isEqualTo("example.com");
    }

    @Test
    void rejectsTooLongUrl() {
        String raw = "https://example.com/" + "a".repeat(LinkUrl.MAX_LENGTH);

        assertThatThrownBy(() -> new LinkUrl(raw)).isInstanceOf(BusinessException.class);
    }
}
