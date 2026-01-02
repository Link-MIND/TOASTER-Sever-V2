package com.app.toaster.share.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.ReportSharedItemUseCase;
import com.app.toaster.share.application.port.in.ReportSharedItemUseCase.ReportResult;
import com.app.toaster.share.domain.ReportReason;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.support.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest(ReportSharedItemController.class)
class ReportSharedItemControllerTest {

    private static final String URL = "/api/v1/shared-collections/7/items/42/reports";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ReportSharedItemUseCase useCase;

    @Test
    void reportsWithReason() throws Exception {
        given(useCase.report(USER_ID, 7L, 42L, ReportReason.PHISHING_OR_MALWARE)).willReturn(new ReportResult(true));

        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"PHISHING_OR_MALWARE\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"hidden\":true}", JsonCompareMode.STRICT));
    }

    @Test
    void ownItemIs400() throws Exception {
        given(useCase.report(USER_ID, 7L, 42L, ReportReason.SPAM))
                .willThrow(new BusinessException(ShareErrorCode.CANNOT_REPORT_OWN_ITEM));

        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"SPAM\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CANNOT_REPORT_OWN_ITEM"));
    }

    @Test
    void missingOrUnknownReasonIs400() throws Exception {
        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(URL).with(signedIn()).contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"NOPE\"}"))
                .andExpect(status().isBadRequest());
    }
}
