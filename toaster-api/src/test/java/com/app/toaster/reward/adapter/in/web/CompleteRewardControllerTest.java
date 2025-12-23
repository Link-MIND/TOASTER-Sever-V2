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

@ControllerTest(CompleteRewardController.class)
class CompleteRewardControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CompleteRewardUseCase completeRewardUseCase;

    @Test
    void returnsWhatWasApplied() throws Exception {
        given(completeRewardUseCase.complete(USER_ID, "tok"))
                .willReturn(new Completed(RewardAction.ADD_COLLECTION_SLOTS, true, null, 15));

        mvc.perform(post("/api/v1/rewards/tok/complete").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applied").value(true))
                .andExpect(jsonPath("$.collectionLimit").value(15));
    }

    @Test
    void notVerifiedYetIs409SoAppRetries() throws Exception {
        given(completeRewardUseCase.complete(USER_ID, "tok"))
                .willThrow(new BusinessException(RewardErrorCode.REWARD_NOT_VERIFIED));

        mvc.perform(post("/api/v1/rewards/tok/complete").with(signedIn()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REWARD_NOT_VERIFIED"));
    }
}
