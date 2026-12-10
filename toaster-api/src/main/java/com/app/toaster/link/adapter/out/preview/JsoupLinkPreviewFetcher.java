package com.app.toaster.link.adapter.out.preview;

import com.app.toaster.link.application.port.out.FetchLinkPreviewPort;
import com.app.toaster.common.url.LinkUrl;
import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Optional;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * OG 태그를 읽어 미리보기를 만든다. 사용자가 넣은 임의 URL 을 서버가 요청하므로
 * 리다이렉트를 직접 따라가며 매 hop 마다 내부망 주소인지 확인한다 (SSRF 방지).
 */
@Component
class JsoupLinkPreviewFetcher implements FetchLinkPreviewPort {

    private static final Logger log = LoggerFactory.getLogger(JsoupLinkPreviewFetcher.class);

    private static final String USER_AGENT = "Mozilla/5.0 (compatible; ToasterBot/1.0; +https://toaster.app)";
    private static final int TIMEOUT_MILLIS = 5_000;
    private static final int MAX_BODY_BYTES = 2 * 1024 * 1024;
    private static final int MAX_REDIRECTS = 5;

    @Override
    public Optional<FetchedPreview> fetch(LinkUrl url) {
        String target = url.value();
        String host = url.host();
        try {
            for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                if (!isPublicHost(host)) {
                    return Optional.empty();
                }
                Connection.Response response = Jsoup.connect(target)
                        .userAgent(USER_AGENT)
                        .timeout(TIMEOUT_MILLIS)
                        .maxBodySize(MAX_BODY_BYTES)
                        .followRedirects(false)
                        .ignoreHttpErrors(true)
                        .execute();
                int status = response.statusCode();
                if (status >= 300 && status < 400 && response.hasHeader("Location")) {
                    URI next = response.url().toURI().resolve(response.header("Location"));
                    if (!isHttp(next)) {
                        return Optional.empty();
                    }
                    target = next.toString();
                    host = next.getHost();
                    continue;
                }
                if (status >= 400) {
                    return Optional.empty();
                }
                return Optional.of(toPreview(response.parse(), response));
            }
        } catch (IOException | URISyntaxException | IllegalArgumentException e) {
            log.debug("Failed to fetch preview: {}", url.value(), e);
        }
        return Optional.empty();
    }

    private static FetchedPreview toPreview(Document doc, Connection.Response response) {
        String title = meta(doc, "og:title");
        return new FetchedPreview(
                title != null ? title : doc.title(),
                firstNonNull(meta(doc, "og:description"), metaName(doc, "description")),
                absoluteMeta(doc, "og:image"),
                meta(doc, "og:site_name"),
                isFrameable(response.header("X-Frame-Options"), response.header("Content-Security-Policy")));
    }

    private static String meta(Document doc, String property) {
        String value = doc.select("meta[property=" + property + "]").attr("content");
        return value.isBlank() ? null : value;
    }

    private static String metaName(Document doc, String name) {
        String value = doc.select("meta[name=" + name + "]").attr("content");
        return value.isBlank() ? null : value;
    }

    private static String absoluteMeta(Document doc, String property) {
        String value = doc.select("meta[property=" + property + "]").attr("abs:content");
        return value.isBlank() ? null : value;
    }

    private static String firstNonNull(String a, String b) {
        return a != null ? a : b;
    }

    /**
     * X-Frame-Options 가 있거나, CSP frame-ancestors 가 와일드카드를 허용하지 않으면 iframe 임베드 불가.
     */
    static boolean isFrameable(String frameOptions, String csp) {
        if (frameOptions != null && !frameOptions.isBlank()) {
            return false;
        }
        if (csp == null) {
            return true;
        }
        for (String directive : csp.toLowerCase(Locale.ROOT).split(";")) {
            String d = directive.strip();
            if (d.startsWith("frame-ancestors")) {
                return d.substring("frame-ancestors".length()).strip().equals("*");
            }
        }
        return true;
    }

    private static boolean isHttp(URI uri) {
        String scheme = uri.getScheme();
        return uri.getHost() != null && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme));
    }

    private static boolean isPublicHost(String host) {
        try {
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (address.isLoopbackAddress() || address.isSiteLocalAddress() || address.isLinkLocalAddress()
                        || address.isAnyLocalAddress() || address.isMulticastAddress()) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
