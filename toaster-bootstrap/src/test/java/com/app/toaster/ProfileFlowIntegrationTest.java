package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialIdentity;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 마이페이지: 닉네임 바꾸기(1~10자), 기본 아바타 고르기. 공용 컬렉션 멤버 목록에도 바꾼 닉네임이 보인다.
 */
class ProfileFlowIntegrationTest extends IntegrationTestSupport {

    @Test
    void changesNicknameAndAvatar() throws Exception {
        String token = access(signIn("profile-1", "profile-ios-1", "IOS"));

        String renamed = perform(patch("/api/v1/users/me/nickname"), token, "{\"nickname\":\"  도리  \"}");
        assertThat(JsonPath.<String>read(renamed, "$.nickname")).isEqualTo("도리");

        String avatars = perform(get("/api/v1/avatars"), token, null);
        assertThat(JsonPath.<List<String>>read(avatars, "$.items[*].key")).containsExactly("crust", "char", "butter", "jam", "mint", "sky");
        assertThat(JsonPath.<String>read(avatars, "$.items[3].imageUrl")).isEqualTo("https://toaster.test/avatars/jam.png");

        String chosen = perform(patch("/api/v1/users/me/avatar"), token, "{\"avatar\":\"jam\"}");
        assertThat(JsonPath.<String>read(chosen, "$.avatar")).isEqualTo("jam");

        String me = perform(get("/api/v1/users/me"), token, null);
        assertThat(JsonPath.<String>read(me, "$.nickname")).isEqualTo("도리");
        assertThat(JsonPath.<String>read(me, "$.avatar")).isEqualTo("jam");
        assertThat(JsonPath.<String>read(me, "$.profileImageUrl")).isEqualTo("https://toaster.test/avatars/jam.png");

        String cleared = perform(patch("/api/v1/users/me/avatar"), token, "{\"avatar\":null}");
        assertThat(JsonPath.<String>read(cleared, "$.profileImageUrl")).isNull();
    }

    @Test
    void rejectsInvalidNicknameAndUnknownAvatar() throws Exception {
        String token = access(signIn("profile-2", "profile-ios-2", "IOS"));

        String tooLong = expect(patch("/api/v1/users/me/nickname"), token, "{\"nickname\":\"열한글자가넘는긴닉네임이\"}", 400);
        assertThat(JsonPath.<String>read(tooLong, "$.code")).isEqualTo("INVALID_NICKNAME");
        String blank = expect(patch("/api/v1/users/me/nickname"), token, "{\"nickname\":\"   \"}", 400);
        assertThat(JsonPath.<String>read(blank, "$.code")).isEqualTo("INVALID_NICKNAME");
        String unknown = expect(patch("/api/v1/users/me/avatar"), token, "{\"avatar\":\"selfie\"}", 400);
        assertThat(JsonPath.<String>read(unknown, "$.code")).isEqualTo("INVALID_AVATAR");
    }

    @Test
    void guestKeepsChosenNicknameWhenLinkingKakao() throws Exception {
        String guest = access(perform(post("/api/v1/auth/guest"), null, "{\"deviceKey\":\"profile-guest-1\",\"platform\":\"IOS\"}"));
        perform(patch("/api/v1/users/me/nickname"), guest, "{\"nickname\":\"내 이름\"}");

        given(verifySocialIdentityPort.verify(eq(SocialProvider.KAKAO), eq(new SocialCredential.Token("kakao-profile-guest"))))
                .willReturn(new SocialIdentity(SocialProvider.KAKAO, "profile-guest-kakao", "카카오닉"));
        String linked = perform(post("/api/v1/auth/link"), guest, "{\"provider\":\"KAKAO\",\"socialToken\":\"kakao-profile-guest\"}");

        assertThat(JsonPath.<String>read(linked, "$.nickname")).isEqualTo("내 이름");
    }

    @Test
    void sharedCollectionMembersSeeNewNickname() throws Exception {
        String owner = access(signIn("profile-owner", "profile-owner-ios", "IOS"));
        perform(patch("/api/v1/users/me/nickname"), owner, "{\"nickname\":\"방장\"}");
        int collectionId = JsonPath.read(expect(post("/api/v1/shared-collections"), owner, "{\"title\":\"같이 보기\"}", 201), "$.id");

        String detail = perform(get("/api/v1/shared-collections/" + collectionId), owner, null);

        assertThat(JsonPath.<List<String>>read(detail, "$.members[*].nickname")).containsExactly("방장");
    }
}
