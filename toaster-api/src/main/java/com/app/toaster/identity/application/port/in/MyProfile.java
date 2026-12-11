package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.SocialProvider;

import java.util.List;

/**
 * @param profileImageUrl 고른 아바타의 이미지 주소. 고르지 않았으면 null (앱이 기본 이미지를 보인다)
 * @param avatar          고른 아바타의 key (예: "crust"). 선택 화면에서 지금 고른 것을 표시할 때 쓴다. 없으면 null
 */
public record MyProfile(long userId, String nickname, String profileImageUrl, String avatar, List<SocialProvider> providers) {
}
