package com.app.toaster.reward.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.reward.application.port.in.CompleteRewardUseCase;
import com.app.toaster.reward.application.port.in.CompleteRewardUseCase.Completed;
import com.app.toaster.reward.application.port.in.CreateRewardTicketUseCase;
import com.app.toaster.reward.application.port.in.CreateRewardTicketUseCase.Ticket;
import com.app.toaster.reward.application.port.in.VerifyAdMobRewardUseCase;
import com.app.toaster.reward.domain.RewardAction;
import com.app.toaster.reward.domain.RewardErrorCode;
import com.app.toaster.support.ControllerTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(CreateRewardTicketController.class)
class CreateRewardTicketControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CreateRewardTicketUseCase createRewardTicketUseCase;

    @Test
    void returnsTokenToPutIntoAdRequest() throws Exception {
        given(createRewardTicketUseCase.create(USER_ID, RewardAction.REVIVE_BURNT_TOAST, 3L, 9L))
                .willReturn(new Ticket("tok", RewardAction.REVIVE_BURNT_TOAST, Instant.parse("2026-10-30T02:00:00Z")));

        mvc.perform(post("/api/v1/rewards").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"REVIVE_BURNT_TOAST\",\"collectionId\":3,\"itemId\":9}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("tok"))
                .andExpect(jsonPath("$.watchUntil").value("2026-10-30T02:00:00Z"));
    }

    @Test
    void unknownActionIs400() throws Exception {
        mvc.perform(post("/api/v1/rewards").with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"FREE_MONEY\"}"))
                .andExpect(status().isBadRequest());
    }
}
