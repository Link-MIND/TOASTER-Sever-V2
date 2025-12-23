package com.app.toaster.identity.adapter.out.social;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

class KakaoAccountUnlinkerTest {

    private static final String UNLINK_URL = KakaoAccessTokenVerifier.API_BASE_URL + "/v1/user/unlink";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer kakao = MockRestServiceServer.bindTo(builder).build();

    @Test
    void unlinksByUserIdWithAdminKey() {
        kakao.expect(requestTo(UNLINK_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "KakaoAK admin-key"))
                .andExpect(content().formDataContains(Map.of("target_id_type", "user_id", "target_id", "12345")))
                .andRespond(withSuccess("{\"id\":12345}", MediaType.APPLICATION_JSON));

        unlinker("admin-key").unlink("12345");

        kakao.verify();
    }

    @Test
    void alreadyUnlinkedUserIsFine() {
        kakao.expect(requestTo(UNLINK_URL))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"msg\":\"NotRegisteredUserException\",\"code\":-101}"));

        assertThatCode(() -> unlinker("admin-key").unlink("12345")).doesNotThrowAnyException();
    }

    @Test
    void otherFailuresPropagate() {
        kakao.expect(requestTo(UNLINK_URL)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> unlinker("admin-key").unlink("12345")).isInstanceOf(HttpServerErrorException.class);
    }

    @Test
    void skipsWithoutAdminKey() {
        unlinker("").unlink("12345");

        kakao.verify();   // 아무 요청도 보내지 않았다
    }

    private KakaoAccountUnlinker unlinker(String adminKey) {
        return new KakaoAccountUnlinker(builder, new KakaoProperties("rest-key", null, List.of(), adminKey, null));
    }
}
