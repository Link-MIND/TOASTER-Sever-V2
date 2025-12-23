package com.app.toaster.collection.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.collection.CollectionApi.Quota;
import com.app.toaster.collection.application.port.in.GetCollectionQuotaUseCase;
import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(GetCollectionQuotaController.class)
class GetCollectionQuotaControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetCollectionQuotaUseCase getCollectionQuotaUseCase;

    @Test
    void returnsUsedLimitAndMax() throws Exception {
        given(getCollectionQuotaUseCase.getQuota(USER_ID)).willReturn(new Quota(10, 10, 200));

        mvc.perform(get("/api/v1/collections/quota").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.used").value(10))
                .andExpect(jsonPath("$.limit").value(10))
                .andExpect(jsonPath("$.max").value(200));
    }
}
