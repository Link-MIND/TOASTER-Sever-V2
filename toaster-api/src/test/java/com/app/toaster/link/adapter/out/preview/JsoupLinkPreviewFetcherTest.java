package com.app.toaster.link.adapter.out.preview;

import static org.assertj.core.api.Assertions.assertThat;

import com.app.toaster.common.url.LinkUrl;
import com.app.toaster.link.application.port.out.FetchLinkPreviewPort.FetchedPreview;
import java.io.IOException;
import java.util.Optional;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 시험 서버는 127.0.0.1 에 뜬다. 운영 규칙(공인 주소만)으로는 접속 자체가 막혀야 하고,
 * 접속을 보려는 테스트는 "허용할 포트" 만 열어 둔 규칙으로 만든다.
 */
class JsoupLinkPreviewFetcherTest {

    private static final String HTML = """
            <html><head><title>문서 제목</title>
            <meta property="og:title" content="OG 제목">
            <meta property="og:description" content="설명">
            <meta property="og:image" content="/img.png">
            <meta property="og:site_name" content="사이트">
            </head><body>본문</body></html>""";

    private MockWebServer site;
    private MockWebServer internal;

    @BeforeEach
    void start() throws IOException {
        site = new MockWebServer();
        site.start();
        internal = new MockWebServer();
        internal.start();
    }

    @AfterEach
    void stop() {
        site.close();
        internal.close();
    }

    /** site 만 "공인 주소" 로 취급한다 */
    private JsoupLinkPreviewFetcher onlySiteAllowed() {
        return new JsoupLinkPreviewFetcher(address -> address.getPort() == site.getPort());
    }

    private static MockResponse html(String body) {
        return new MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "text/html; charset=utf-8")
                .addHeader("X-Frame-Options", "DENY")
                .body(body)
                .build();
    }

    private static MockResponse redirect(String location) {
        return new MockResponse.Builder().code(302).addHeader("Location", location).build();
    }

    @Test
    void readsOgTagsFromAllowedSite() {
        site.enqueue(html(HTML));

        Optional<FetchedPreview> preview = onlySiteAllowed().fetch(new LinkUrl(site.url("/post").toString()));

        assertThat(preview).hasValueSatisfying(p -> {
            assertThat(p.title()).isEqualTo("OG 제목");
            assertThat(p.description()).isEqualTo("설명");
            assertThat(p.imageUrl()).isEqualTo(site.url("/img.png").toString());
            assertThat(p.siteName()).isEqualTo("사이트");
            assertThat(p.frameable()).isFalse();
        });
    }

    @Test
    void productionRuleRefusesLoopbackByNameAndByIpLiteral() {
        JsoupLinkPreviewFetcher fetcher = new JsoupLinkPreviewFetcher();   // 운영 규칙: 공인 주소만

        assertThat(fetcher.fetch(new LinkUrl("http://localhost:" + site.getPort() + "/"))).isEmpty();
        assertThat(fetcher.fetch(new LinkUrl("http://127.0.0.1:" + site.getPort() + "/"))).isEmpty();
        assertThat(fetcher.fetch(new LinkUrl("http://[::1]:" + site.getPort() + "/"))).isEmpty();
        // 문자열로는 127.0.0.1 이 아니지만 결국 127.0.0.1 로 풀리는 표기들
        assertThat(fetcher.fetch(new LinkUrl("http://2130706433:" + site.getPort() + "/"))).isEmpty();
        assertThat(fetcher.fetch(new LinkUrl("http://127.1:" + site.getPort() + "/"))).isEmpty();
        assertThat(fetcher.fetch(new LinkUrl("http://[::ffff:127.0.0.1]:" + site.getPort() + "/"))).isEmpty();
        assertThat(site.getRequestCount()).isZero();   // 연결조차 안 됨
    }

    @Test
    void refusesRedirectIntoNonPublicAddress() {
        site.enqueue(redirect("http://127.0.0.1:" + internal.getPort() + "/admin"));
        internal.enqueue(html(HTML));

        assertThat(onlySiteAllowed().fetch(new LinkUrl(site.url("/go").toString()))).isEmpty();
        assertThat(internal.getRequestCount()).isZero();
    }

    @Test
    void followsRedirectsWithinAllowedSites() {
        site.enqueue(redirect("/moved"));
        site.enqueue(html(HTML));

        assertThat(onlySiteAllowed().fetch(new LinkUrl(site.url("/old").toString())))
                .hasValueSatisfying(p -> assertThat(p.title()).isEqualTo("OG 제목"));
    }

    @Test
    void refusesNonHttpRedirectAndTooManyHops() {
        site.enqueue(redirect("file:///etc/passwd"));
        assertThat(onlySiteAllowed().fetch(new LinkUrl(site.url("/a").toString()))).isEmpty();

        for (int i = 0; i < 7; i++) {
            site.enqueue(redirect("/loop" + i));
        }
        assertThat(onlySiteAllowed().fetch(new LinkUrl(site.url("/b").toString()))).isEmpty();
    }

    @Test
    void ignoresNonHtmlAndErrors() {
        site.enqueue(new MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body("{}").build());
        assertThat(onlySiteAllowed().fetch(new LinkUrl(site.url("/json").toString()))).isEmpty();

        site.enqueue(new MockResponse.Builder().code(404).body("no").build());
        assertThat(onlySiteAllowed().fetch(new LinkUrl(site.url("/missing").toString()))).isEmpty();
    }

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
