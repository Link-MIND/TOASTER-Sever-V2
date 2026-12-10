package com.app.toaster.link.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase.WeeklyLinkStats;
import com.app.toaster.support.ControllerTest;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(GetWeeklyLinkStatsController.class)
class GetWeeklyLinkStatsControllerTest {

    private static final Instant MONDAY_KST = Instant.parse("2026-10-25T15:00:00Z");

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetWeeklyLinkStatsUseCase getWeeklyLinkStatsUseCase;

    @Test
    void defaultsToSeoul() throws Exception {
        given(getWeeklyLinkStatsUseCase.getWeeklyStats(USER_ID, ZoneId.of("Asia/Seoul")))
                .willReturn(new WeeklyLinkStats(MONDAY_KST, 12, 5));

        mvc.perform(get("/api/v1/links/weekly-stats").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weekStart").value("2026-10-25T15:00:00Z"))
                .andExpect(jsonPath("$.saved").value(12))
                .andExpect(jsonPath("$.read").value(5));
    }

    @Test
    void usesGivenTimezone() throws Exception {
        given(getWeeklyLinkStatsUseCase.getWeeklyStats(USER_ID, ZoneId.of("America/New_York")))
                .willReturn(new WeeklyLinkStats(MONDAY_KST, 0, 0));

        mvc.perform(get("/api/v1/links/weekly-stats").param("timezone", "America/New_York").with(signedIn()))
                .andExpect(status().isOk());
    }

    @Test
    void unknownTimezoneIs400() throws Exception {
        mvc.perform(get("/api/v1/links/weekly-stats").param("timezone", "Mars/Base").with(signedIn()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }
}
