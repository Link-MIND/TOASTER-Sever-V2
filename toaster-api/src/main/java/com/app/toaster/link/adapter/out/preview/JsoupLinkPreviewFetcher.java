package com.app.toaster.link.adapter.out.preview;

import com.app.toaster.link.application.port.out.FetchLinkPreviewPort;
import com.app.toaster.common.url.LinkUrl;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.nio.charset.Charset;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * OG 태그를 읽어 미리보기를 만든다. 사용자가 넣은 임의 URL 을 서버가 요청하므로 SSRF 를 막는다:
 * <ul>
 *   <li>소켓이 연결되는 순간 그 IP 가 공인 주소인지 본다 ({@link GuardedSocketFactory}, {@link PublicAddresses}).
 *       검사와 접속 사이에 DNS 답이 바뀌는 틈(DNS rebinding)도, IP 를 직접 쓴 URL 도 같은 곳에서 막힌다.</li>
 *   <li>리다이렉트는 직접 따라가며 http/https 만, 최대 {@value #MAX_REDIRECTS}번. 각 hop 도 같은 소켓 검사를 거친다.</li>
 *   <li>프록시를 쓰지 않고, HTML 만, 앞 {@value #MAX_BODY_BYTES} 바이트만 읽는다.</li>
 * </ul>
 * HTTP 는 OkHttp, HTML 파싱은 Jsoup.
 */
@Component
class JsoupLinkPreviewFetcher implements FetchLinkPreviewPort {

    private static final Logger log = LoggerFactory.getLogger(JsoupLinkPreviewFetcher.class);

    private static final String USER_AGENT = "Mozilla/5.0 (compatible; ToasterBot/1.0; +https://toaster.app)";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int MAX_BODY_BYTES = 2 * 1024 * 1024;
    private static final int MAX_REDIRECTS = 5;

    private final OkHttpClient client;

    JsoupLinkPreviewFetcher() {
        this(address -> PublicAddresses.isPublic(address.getAddress()));
    }

    /** 테스트용: 접속을 허용할 주소 규칙을 바꾼다 */
    JsoupLinkPreviewFetcher(Predicate<InetSocketAddress> allowedAddress) {
        this.client = new OkHttpClient.Builder()
                .socketFactory(new GuardedSocketFactory(allowedAddress))
                .proxy(Proxy.NO_PROXY)
                .followRedirects(false)
                .followSslRedirects(false)
                .retryOnConnectionFailure(false)
                .connectTimeout(TIMEOUT)
                .readTimeout(TIMEOUT)
                .callTimeout(TIMEOUT)
                .build();
    }

    @Override
    public Optional<FetchedPreview> fetch(LinkUrl url) {
        HttpUrl target = HttpUrl.parse(url.value());
        if (target == null) {
            return Optional.empty();
        }
        try {
            for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                Request request = new Request.Builder()
                        .url(target)
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "text/html,application/xhtml+xml;q=0.9,*/*;q=0.1")
                        .build();
                try (Response response = client.newCall(request).execute()) {
                    if (response.isRedirect()) {
                        String location = response.header("Location");
                        // HttpUrl 은 http/https 만 만든다 → 다른 scheme 이면 null
                        target = location == null ? null : target.resolve(location);
                        if (target == null) {
                            return Optional.empty();
                        }
                        continue;
                    }
                    if (!response.isSuccessful()) {
                        return Optional.empty();
                    }
                    return parse(response);
                }
            }
        } catch (GuardedSocketFactory.BlockedAddressException e) {
            // 내부 주소 IP 만 남긴다 (사용자가 넣은 URL 은 로그에 쓰지 않는다)
            log.warn("미리보기 수집: 공인 주소가 아닌 곳으로의 연결을 막음 ({})", e.getMessage());
        } catch (IOException | IllegalArgumentException e) {
            log.debug("Failed to fetch preview", e);
        }
        return Optional.empty();
    }

    private static Optional<FetchedPreview> parse(Response response) throws IOException {
        ResponseBody body = response.body();
        MediaType type = body.contentType();
        if (type != null && !isHtml(type)) {
            return Optional.empty();
        }
        byte[] head;
        try (InputStream in = body.byteStream()) {
            head = in.readNBytes(MAX_BODY_BYTES);
        }
        Charset charset = type == null ? null : type.charset();
        Document doc = Jsoup.parse(new ByteArrayInputStream(head), charset == null ? null : charset.name(),
                response.request().url().toString());
        return Optional.of(toPreview(doc, response.header("X-Frame-Options"), response.header("Content-Security-Policy")));
    }

    private static boolean isHtml(MediaType type) {
        String subtype = type.subtype().toLowerCase(Locale.ROOT);
        return subtype.equals("html") || subtype.equals("xhtml+xml");
    }

    private static FetchedPreview toPreview(Document doc, String frameOptions, String csp) {
        String title = meta(doc, "og:title");
        return new FetchedPreview(
                title != null ? title : doc.title(),
                firstNonNull(meta(doc, "og:description"), metaName(doc, "description")),
                absoluteMeta(doc, "og:image"),
                meta(doc, "og:site_name"),
                isFrameable(frameOptions, csp));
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
}
