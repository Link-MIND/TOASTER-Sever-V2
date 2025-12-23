package com.app.toaster.common.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.event.KeyValuePair;

class AccessLogIntegrationTest extends IntegrationTestSupport {

    private final Logger accessLogger = (Logger) LoggerFactory.getLogger(AccessLogFilter.ACCESS_LOGGER);
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    @BeforeEach
    void attach() {
        appender.start();
        accessLogger.addAppender(appender);
    }

    @AfterEach
    void detach() {
        accessLogger.detachAppender(appender);
    }

    @Test
    void logsOneLinePerApiWithUserAndRoutePattern() throws Exception {
        String token = access(signIn("access-log-1", "ios-access-log", "IOS"));
        long userId = JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");
        appender.list.clear();

        String saved = perform(post("/api/v1/links"), token, "{\"url\":\"https://example.com/access-log?secret=1\"}");
        long linkId = ((Number) JsonPath.read(saved, "$.id")).longValue();
        mvc.perform(get("/api/v1/links/" + linkId).header("Authorization", "Bearer " + token)
                        .header(AccessLogFilter.REQUEST_ID_HEADER, "client-req-0001"))
                .andExpect(header().string(AccessLogFilter.REQUEST_ID_HEADER, "client-req-0001"));

        assertThat(appender.list).hasSize(2);
        Map<String, Object> create = fields(appender.list.get(0));
        assertThat(create).containsEntry("method", "POST")
                .containsEntry("route", "/api/v1/links")
                .containsEntry("api", "SaveLinkController#save")
                .containsEntry("userId", String.valueOf(userId));
        assertThat(appender.list.get(0).getMDCPropertyMap()).containsKey(AccessLogFilter.MDC_REQUEST_ID);

        Map<String, Object> read = fields(appender.list.get(1));
        assertThat(read.get("route")).isEqualTo("/api/v1/links/{linkId}");   // id 가 아니라 패턴
        assertThat(appender.list.get(1).getMDCPropertyMap())
                .containsEntry(AccessLogFilter.MDC_REQUEST_ID, "client-req-0001");
        // 본문·쿼리(secret=1)는 어디에도 남지 않는다
        assertThat(appender.list).noneMatch(e -> e.toString().contains("secret") || fields(e).toString().contains("secret"));
    }

    @Test
    void rejectedRequestIsLoggedWithMaskedPathAndErrorCode() throws Exception {
        expect(post("/api/v1/rewards/abcdefghijklmnopqrstuvwxyz012345/complete"), null, null, 401);
        String token = access(signIn("access-log-2", "ios-access-log-2", "IOS"));
        expect(post("/api/v1/links"), token, "{\"url\":\"not a url\"}", 400);

        Map<String, Object> unauthorized = fields(appender.list.get(0));
        assertThat(unauthorized).containsEntry("status", 401)
                .containsEntry("route", "/api/v1/rewards/{token}/complete")
                .containsEntry("api", "-")
                .doesNotContainKey("userId");
        Map<String, Object> invalid = fields(appender.list.getLast());
        assertThat(invalid).containsEntry("status", 400).containsKey("errorCode");
    }

    private static Map<String, Object> fields(ILoggingEvent event) {
        List<KeyValuePair> pairs = event.getKeyValuePairs() == null ? List.of() : event.getKeyValuePairs();
        return pairs.stream().collect(Collectors.toMap(p -> p.key, p -> p.value));
    }
}
