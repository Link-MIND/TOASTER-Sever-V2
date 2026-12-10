package com.app.toaster.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AccessLogFilterTest {

    @Test
    void masksIdsAndTokensInUnmatchedPaths() {
        assertThat(AccessLogFilter.maskPath("/api/v1/links/123")).isEqualTo("/api/v1/links/{id}");
        assertThat(AccessLogFilter.maskPath("/api/v1/invites/Zx8KqP0aB1cD2eF3g"))
                .isEqualTo("/api/v1/invites/{token}");
        assertThat(AccessLogFilter.maskPath("/toast/detail")).isEqualTo("/toast/detail");
        assertThat(AccessLogFilter.maskPath("/")).isEqualTo("/");
    }
}
