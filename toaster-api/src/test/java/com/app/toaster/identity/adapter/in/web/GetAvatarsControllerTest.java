package com.app.toaster.identity.adapter.in.web;

import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.identity.application.port.in.GetAvatarsUseCase;
import com.app.toaster.identity.application.port.in.GetAvatarsUseCase.AvatarOption;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(GetAvatarsController.class)
class GetAvatarsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetAvatarsUseCase getAvatarsUseCase;

    @Test
    void listsAvatars() throws Exception {
        given(getAvatarsUseCase.getAvatars()).willReturn(List.of(
                new AvatarOption("crust", "https://toaster.test/avatars/crust.png"),
                new AvatarOption("char", "https://toaster.test/avatars/char.png")));

        mvc.perform(get("/api/v1/avatars").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].key").value("crust"))
                .andExpect(jsonPath("$.items[1].imageUrl").value("https://toaster.test/avatars/char.png"));
    }
}
