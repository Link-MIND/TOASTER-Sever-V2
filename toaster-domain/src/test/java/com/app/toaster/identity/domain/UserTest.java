package com.app.toaster.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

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
}
