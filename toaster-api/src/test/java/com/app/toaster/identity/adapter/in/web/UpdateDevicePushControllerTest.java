package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.DEVICE_ID;
import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.UpdateDevicePushUseCase;
import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(UpdateDevicePushController.class)
class UpdateDevicePushControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UpdateDevicePushUseCase updateDevicePushUseCase;

    @Test
    void updatesThisDevice() throws Exception {
        mvc.perform(patch("/api/v1/devices/me/push").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pushToken\":\"fcm-1\",\"enabled\":true}"))
                .andExpect(status().isNoContent());
        then(updateDevicePushUseCase).should().update(USER_ID, DEVICE_ID, "fcm-1", true);
    }

    @Test
    void tokenIsOptional() throws Exception {
        mvc.perform(patch("/api/v1/devices/me/push").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":false}"))
                .andExpect(status().isNoContent());
        then(updateDevicePushUseCase).should().update(USER_ID, DEVICE_ID, null, false);
    }

    @Test
    void enabledIsRequired() throws Exception {
        mvc.perform(patch("/api/v1/devices/me/push").with(signedIn())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pushToken\":\"fcm-1\"}"))
                .andExpect(status().isBadRequest());
    }
}
