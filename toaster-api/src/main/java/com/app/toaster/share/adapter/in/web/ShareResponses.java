package com.app.toaster.share.adapter.in.web;

import com.app.toaster.share.application.port.in.MemberView;
import com.app.toaster.share.application.port.in.SharedCollectionSummary;
import com.app.toaster.share.application.port.in.SharedItemView;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedItem;
import java.time.Instant;

/**
 * share API 들이 같이 쓰는 응답 모양.
 */
final class ShareResponses {

    private ShareResponses() {
    }

    record SharedCollectionResponse(long id, String title, long ownerId, MemberRole myRole, int memberCount,
                                    Instant createdAt, Instant updatedAt) {

        static SharedCollectionResponse from(SharedCollectionSummary s) {
            var c = s.collection();
            return new SharedCollectionResponse(c.id(), c.title(), c.ownerId(), s.myRole(), s.memberCount(),
                    c.createdAt(), c.updatedAt());
        }
    }

    record MemberResponse(long userId, String nickname, MemberRole role, Instant joinedAt) {

        static MemberResponse from(MemberView m) {
            return new MemberResponse(m.userId(), m.nickname(), m.role(), m.joinedAt());
        }
    }

    record InviteResponse(long id, MemberRole role, String url, Instant createdAt, Instant expiresAt) {

        static InviteResponse from(Invite invite, InviteUrls urls) {
            return new InviteResponse(invite.id(), invite.role(), urls.of(invite.token()), invite.createdAt(),
                    invite.expiresAt());
        }
    }

    /**
     * @param burnsAt 이 시각까지 올린 사람 외에 아무도 안 읽으면 탄다. 누군가 읽었으면(saved=true) 의미 없음
     * @param saved   올린 사람 외의 멤버가 한 번이라도 읽어 영구히 지켜진 토스트
     */
    record SharedItemResponse(long id, String url, String title, AddedBy addedBy, Instant addedAt,
                              Instant burnsAt, boolean saved, boolean burnt, long readCount, boolean readByMe,
                              Preview preview) {

        static SharedItemResponse from(SharedItemView view) {
            SharedItem item = view.item();
            var p = view.preview();
            return new SharedItemResponse(item.id(), item.url().value(), view.displayTitle(),
                    item.addedBy() == null ? null : new AddedBy(item.addedBy(), view.addedByNickname()),
                    item.addedAt(), item.burnsAt(), item.firstReadAt() != null, view.burnt(),
                    view.readCount(), view.readByMe(),
                    p == null ? null : new Preview(p.title(), p.description(), p.imageUrl(), p.siteName(), p.frameable()));
        }
    }

    record AddedBy(long userId, String nickname) {
    }

    record Preview(String title, String description, String imageUrl, String siteName, boolean frameable) {
    }
}
