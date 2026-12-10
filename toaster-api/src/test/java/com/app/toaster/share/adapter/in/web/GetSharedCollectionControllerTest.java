package com.app.toaster.share.adapter.in.web;

import static com.app.toaster.support.AuthRequests.USER_ID;
import static com.app.toaster.support.AuthRequests.signedIn;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.support.ControllerTest;
import com.app.toaster.support.Fixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.app.toaster.share.application.port.in.GetSharedCollectionUseCase;
import com.app.toaster.share.application.port.in.GetSharedCollectionUseCase.SharedCollectionDetail;
import com.app.toaster.share.application.port.in.MemberView;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.SharedCollection;
import java.util.List;

@ControllerTest({GetSharedCollectionController.class, InviteUrls.class})
class GetSharedCollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    GetSharedCollectionUseCase useCase;

    @Test
    void returnsMembersAndInviteUrls() throws Exception {
        var collection = new SharedCollection(5L, USER_ID, "여행", Fixtures.NOW, Fixtures.NOW, null);
        var invite = new Invite(9L, 5L, "tok123", MemberRole.VIEWER, USER_ID, Fixtures.NOW,
                Fixtures.NOW.plus(Invite.TTL), null);
        given(useCase.get(USER_ID, 5L)).willReturn(new SharedCollectionDetail(collection, MemberRole.OWNER,
                List.of(new MemberView(USER_ID, "도리", MemberRole.OWNER, Fixtures.NOW)), List.of(invite)));

        mvc.perform(get("/api/v1/shared-collections/5").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].nickname").value("도리"))
                .andExpect(jsonPath("$.invites[0].url").value("https://toaster.test/i/tok123"))
                .andExpect(jsonPath("$.invites[0].role").value("VIEWER"));
    }

    @Test
    void nonMemberIs404() throws Exception {
        given(useCase.get(USER_ID, 5L)).willThrow(new BusinessException(ShareErrorCode.SHARED_COLLECTION_NOT_FOUND));

        mvc.perform(get("/api/v1/shared-collections/5").with(signedIn()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SHARED_COLLECTION_NOT_FOUND"));
    }
}
