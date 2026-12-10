package com.app.toaster.support;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.out.DisconnectSocialAccountPort;
import com.app.toaster.identity.application.port.out.VerifySocialIdentityPort;
import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.link.application.port.in.RefreshLinkPreviewUseCase;
import com.app.toaster.link.application.port.out.FetchLinkPreviewPort;
import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * 실제 HTTP 흐름 (H2 또는 SPRING_DATASOURCE_URL 로 지정한 Postgres + Flyway 스키마).
 * 외부 호출(소셜 검증, OG 수집)만 mock 한다. 모든 통합 테스트가 같은 컨텍스트·DB 를 공유하므로
 * 각 테스트는 서로 다른 소셜 subject 를 쓴다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(IntegrationTestSupport.TestClockConfig.class)
public abstract class IntegrationTestSupport {

    @TestConfiguration
    static class TestClockConfig {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock();
        }
    }

    @Autowired
    protected MutableClock clock;

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcClient jdbc;

    @Autowired
    protected RefreshLinkPreviewUseCase refreshLinkPreviewUseCase;

    @MockitoBean
    protected VerifySocialIdentityPort verifySocialIdentityPort;

    @MockitoBean
    protected FetchLinkPreviewPort fetchLinkPreviewPort;

    @MockitoBean
    protected DisconnectSocialAccountPort disconnectSocialAccountPort;

    protected String signIn(String subject, String deviceKey, String platform) throws Exception {
        return signIn(subject, deviceKey, platform, SocialProvider.KAKAO);
    }

    protected String signIn(String subject, String deviceKey, String platform, SocialProvider provider) throws Exception {
        given(verifySocialIdentityPort.verify(eq(provider), eq(new SocialCredential.Token("token-" + subject))))
                .willReturn(new SocialIdentity(provider, subject, "닉네임"));
        return perform(post("/api/v1/auth/sign-in"), null, """
                {"provider":"%s","socialToken":"token-%s","deviceKey":"%s","platform":"%s"}
                """.formatted(provider, subject, deviceKey, platform));
    }

    protected static String access(String signInResponse) {
        return JsonPath.read(signInResponse, "$.accessToken");
    }

    /**
     * 200 을 기대하고 응답 본문을 돌려준다.
     */
    protected String perform(MockHttpServletRequestBuilder request, String token, String body) throws Exception {
        return expect(request, token, body, 200);
    }

    protected String expect(MockHttpServletRequestBuilder request, String token, String body, int expectedStatus)
            throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(body == null ? request : json(request, body))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
    }

    protected void noContent(MockHttpServletRequestBuilder request, String token, String body) throws Exception {
        expect(request, token, body, 204);
    }

    protected static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    protected long count(String sql, long id) {
        return jdbc.sql(sql).param(id).query(Long.class).single();
    }

    private static MockHttpServletRequestBuilder post(String url) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url);
    }
}
