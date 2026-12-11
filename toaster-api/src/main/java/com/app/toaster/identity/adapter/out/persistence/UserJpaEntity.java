package com.app.toaster.identity.adapter.out.persistence;

import com.app.toaster.identity.domain.Avatar;
import com.app.toaster.identity.domain.User;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nickname;
    /** Avatar 의 key. users.profile_image_url 컬럼은 더 쓰지 않는다 (V11) */
    private String avatar;
    private Instant createdAt;

    protected UserJpaEntity() {
    }

    static UserJpaEntity from(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.id = user.id();
        entity.nickname = user.nickname();
        entity.avatar = user.avatar() == null ? null : user.avatar().key();
        entity.createdAt = user.createdAt();
        return entity;
    }

    User toDomain() {
        // 모르는 key(지운 아바타 등)는 고르지 않은 것으로 본다
        return new User(id, nickname, Avatar.fromKey(avatar).orElse(null), createdAt);
    }
}
