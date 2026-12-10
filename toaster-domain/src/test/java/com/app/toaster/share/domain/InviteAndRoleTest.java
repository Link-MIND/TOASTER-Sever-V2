package com.app.toaster.share.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.app.toaster.common.error.BusinessException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class InviteAndRoleTest {

    private static final Instant NOW = Instant.parse("2026-10-29T00:00:00Z");

    @Test
    void inviteTokenIsUrlSafeAndUnguessable() {
        Invite a = Invite.issue(1L, MemberRole.EDITOR, 1L, NOW);
        Invite b = Invite.issue(1L, MemberRole.EDITOR, 1L, NOW);

        assertThat(a.token()).hasSize(32).matches("[A-Za-z0-9_-]+").isNotEqualTo(b.token());
        assertThat(a.isUsableAt(NOW)).isTrue();
        assertThat(a.revoke(NOW).isUsableAt(NOW)).isFalse();
    }

    @Test
    void inviteExpiresAfterTtl() {
        Invite invite = Invite.issue(1L, MemberRole.VIEWER, 1L, NOW);

        assertThat(invite.expiresAt()).isEqualTo(NOW.plus(Duration.ofDays(7)));
        assertThat(invite.isUsableAt(invite.expiresAt().minusNanos(1000))).isTrue();
        assertThat(invite.isUsableAt(invite.expiresAt())).isFalse();
        assertThat(invite.isRevoked()).isFalse();   // 만료는 끈 것과 다르다 (기록은 그대로)
    }

    @Test
    void cannotInviteAsOwner() {
        assertThatThrownBy(() -> Invite.issue(1L, MemberRole.OWNER, 1L, NOW))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).errorCode())
                .isEqualTo(ShareErrorCode.INVALID_INVITE_ROLE);
    }

    @Test
    void rolePermissions() {
        assertThat(MemberRole.OWNER.canManage()).isTrue();
        assertThat(MemberRole.EDITOR.canManage()).isFalse();
        assertThat(MemberRole.EDITOR.canAddItems()).isTrue();
        assertThat(MemberRole.VIEWER.canAddItems()).isFalse();
        assertThat(MemberRole.EDITOR.outranks(MemberRole.VIEWER)).isTrue();
        assertThat(MemberRole.VIEWER.outranks(MemberRole.EDITOR)).isFalse();
    }

    @Test
    void successionGoesToEarliestMember() {
        Member late = Member.join(1L, 3L, MemberRole.EDITOR, NOW.plusSeconds(10));
        Member early = Member.join(1L, 4L, MemberRole.VIEWER, NOW);

        assertThat(List.of(late, early).stream().min(Member.BY_SENIORITY)).contains(early);
    }

    @Test
    void sharedCollectionTitleRules() {
        assertThat(SharedCollection.create(1L, "  여행 ", NOW).title()).isEqualTo("여행");
        assertThatThrownBy(() -> SharedCollection.create(1L, "가".repeat(31), NOW))
                .isInstanceOf(BusinessException.class);
    }
}
