package com.app.toaster.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class UserTest {

    private static final Instant NOW = Instant.parse("2026-12-09T00:00:00Z");

    @Test
    void guestStartsWithGuestNickname() {
        assertThat(User.registerGuest(NOW).nickname()).isEqualTo("게스트");
    }

    @Test
    void renamedToSocialNicknameButKeepsNameWhenBlank() {
        User guest = new User(7L, "게스트", null, NOW);

        assertThat(guest.renamedTo("  카카오닉 ").nickname()).isEqualTo("카카오닉");
        assertThat(guest.renamedTo("  ")).isEqualTo(guest);
        assertThat(guest.renamedTo(null)).isEqualTo(guest);
        assertThat(guest.renamedTo("가".repeat(60)).nickname()).hasSize(50);
        assertThat(guest.renamedTo("카카오닉").id()).isEqualTo(7L);
    }

    @Test
    void chosenNicknameIsOneToTenCharacters() {
        User user = new User(7L, "토스터", Avatar.JAM, NOW);

        assertThat(user.withChosenNickname("  도리  ").nickname()).isEqualTo("도리");
        assertThat(user.withChosenNickname("가".repeat(10)).nickname()).hasSize(10);
        assertThat(user.withChosenNickname("🍞".repeat(10)).nickname()).isEqualTo("🍞".repeat(10));   // 이모지도 한 글자
        assertThat(user.withChosenNickname("토스터").avatar()).isEqualTo(Avatar.JAM);

        for (String invalid : new String[]{null, "", "   ", "가".repeat(11), "두 줄\n이름", "탭\t이름"}) {
            assertThatThrownBy(() -> user.withChosenNickname(invalid))
                    .isInstanceOf(BusinessException.class)
                    .extracting(e -> ((BusinessException) e).errorCode())
                    .isEqualTo(IdentityErrorCode.INVALID_NICKNAME);
        }
    }

    @Test
    void guestNicknameIsOnlyTheUntouchedDefault() {
        User guest = User.registerGuest(NOW);

        assertThat(guest.hasGuestNickname()).isTrue();
        assertThat(guest.withChosenNickname("도리").hasGuestNickname()).isFalse();
    }

    @Test
    void avatarCanBeChosenAndCleared() {
        User user = User.register("도리", NOW);

        assertThat(user.withAvatar(Avatar.MINT).avatar()).isEqualTo(Avatar.MINT);
        assertThat(user.withAvatar(Avatar.MINT).withAvatar(null).avatar()).isNull();
    }

    @Test
    void avatarKeysRoundTrip() {
        for (Avatar avatar : Avatar.values()) {
            assertThat(Avatar.fromKey(avatar.key())).contains(avatar);
        }
        assertThat(Avatar.CRUST.key()).isEqualTo("crust");
        assertThat(Avatar.fromKey("CRUST")).isEmpty();
        assertThat(Avatar.fromKey("selfie")).isEmpty();
        assertThat(Avatar.fromKey(null)).isEmpty();
    }
}
