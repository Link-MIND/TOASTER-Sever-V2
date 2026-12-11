package com.app.toaster.share.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.ImportSharedItemsUseCase;
import com.app.toaster.share.application.port.in.ImportSharedItemsUseCase.ImportResult;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.support.ControllerTest;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(ImportSharedItemsController.class)
class ImportSharedItemsControllerTest {

    private static final String URL = "/api/v1/shared-collections/5/items/import";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ImportSharedItemsUseCase useCase;

    @Test
    void returnsCounts() throws Exception {
        given(useCase.importLinks(USER_ID, 5L, List.of(1L, 2L, 3L))).willReturn(new ImportResult(2, 0, 1, 0));

        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"linkIds\":[1,2,3]}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"added\":2,\"rekindled\":0,\"unchanged\":1,\"skipped\":0}", JsonCompareMode.STRICT));
    }

    @Test
    void overHourlyLimitTellsRemaining() throws Exception {
        given(useCase.importLinks(USER_ID, 5L, List.of(1L)))
                .willThrow(new BusinessException(ShareErrorCode.IMPORT_LIMIT_EXCEEDED, Map.of("remaining", 0)));

        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"linkIds\":[1]}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("IMPORT_LIMIT_EXCEEDED"))
                .andExpect(jsonPath("$.remaining").value(0));
    }

    @Test
    void emptyOrTooManyIdsIs400() throws Exception {
        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"linkIds\":[]}"))
                .andExpect(status().isBadRequest());
        String ids = LongStream.rangeClosed(1, 31).boxed().toList().toString();
        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"linkIds\":" + ids + "}"))
                .andExpect(status().isBadRequest());
    }
}
