package com.app.toaster.identity.application.port.in;

public interface ChangeAvatarUseCase {

    /** avatarKey 가 null 이면 고른 아바타를 지운다(기본 이미지). 바뀐 프로필을 돌려준다 */
    MyProfile changeAvatar(long userId, String avatarKey);
}
