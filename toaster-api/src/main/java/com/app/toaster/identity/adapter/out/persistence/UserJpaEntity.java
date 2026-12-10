package com.app.toaster.identity.adapter.out.persistence;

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
    private String profileImageUrl;
    private Instant createdAt;

    protected UserJpaEntity() {
    }

    static UserJpaEntity from(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.id = user.id();
        entity.nickname = user.nickname();
        entity.profileImageUrl = user.profileImageUrl();
        entity.createdAt = user.createdAt();
        return entity;
    }

    User toDomain() {
        return new User(id, nickname, profileImageUrl, createdAt);
    }
}
