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

@ControllerTest(AdMobSsvController.class)
class AdMobSsvControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    VerifyAdMobRewardUseCase verifyAdMobRewardUseCase;

    @Test
    void isPublicAndPassesRawQuery() throws Exception {
        given(verifyAdMobRewardUseCase.verify("custom_data=a%2Bb&signature=s&key_id=1")).willReturn(true);

        // URI 로 넘겨야 MockMvc 가 %2B 를 다시 인코딩하지 않는다 (서명은 원문 그대로 검증해야 함)
            mvc.perform(get(java.net.URI.create("/api/v1/rewards/admob/ssv?custom_data=a%2Bb&signature=s&key_id=1")))
                .andExpect(status().isOk());
    }

    @Test
    void badSignatureIs403() throws Exception {
        given(verifyAdMobRewardUseCase.verify(anyString())).willReturn(false);

        mvc.perform(get("/api/v1/rewards/admob/ssv?signature=x&key_id=1"))
                .andExpect(status().isForbidden());
    }
}
