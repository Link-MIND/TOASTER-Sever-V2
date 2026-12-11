package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.identity.domain.Avatar;
import com.app.toaster.identity.domain.SocialProvider;
import com.app.toaster.identity.domain.User;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/** 사용자 → 내 프로필 응답. 아바타 key 를 이미지 주소로 바꾼다 */
@Component
@EnableConfigurationProperties(ProfileProperties.class)
class ProfileAssembler {

    private final ProfileProperties properties;

    ProfileAssembler(ProfileProperties properties) {
        this.properties = properties;
    }

    MyProfile profile(User user, List<SocialProvider> providers) {
        Avatar avatar = user.avatar();
        return new MyProfile(user.id(), user.nickname(), avatar == null ? null : imageUrl(avatar),
                avatar == null ? null : avatar.key(), providers);
    }

    /** 주소가 설정되지 않았으면 null */
    String imageUrl(Avatar avatar) {
        return properties.avatarBaseUrl().isEmpty() ? null : properties.avatarBaseUrl() + avatar.key() + ".png";
    }
}
