package com.app.toaster.share.adapter.out.persistence;

import com.app.toaster.share.domain.Member;
import com.app.toaster.share.domain.MemberRole;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "shared_members")
class SharedMemberJpaEntity {

    @EmbeddedId
    private SharedMemberId id;
    @Enumerated(EnumType.STRING)
    private MemberRole role;
    private Instant joinedAt;

    protected SharedMemberJpaEntity() {
    }

    static SharedMemberJpaEntity from(Member member) {
        SharedMemberJpaEntity entity = new SharedMemberJpaEntity();
        entity.id = new SharedMemberId(member.collectionId(), member.userId());
        entity.role = member.role();
        entity.joinedAt = member.joinedAt();
        return entity;
    }

    Member toDomain() {
        return new Member(id.collectionId(), id.userId(), role, joinedAt);
    }
}
