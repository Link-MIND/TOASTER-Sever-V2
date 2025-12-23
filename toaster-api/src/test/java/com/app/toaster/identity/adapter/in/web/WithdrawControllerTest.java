package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.DEVICE_ID;
import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.app.toaster.identity.application.port.in.WithdrawUseCase;

@ControllerTest(WithdrawController.class)
class WithdrawControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    WithdrawUseCase withdrawUseCase;

    @Test
    void withdrawsCurrentUser() throws Exception {
        mvc.perform(delete("/api/v1/users/me").with(signedIn()))
                .andExpect(status().isNoContent());

        then(withdrawUseCase).should().withdraw(USER_ID);
    }

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(delete("/api/v1/users/me")).andExpect(status().isUnauthorized());
    }
}
