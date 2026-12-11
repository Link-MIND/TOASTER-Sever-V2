package com.app.toaster.identity.application.port.in;

public interface ChangeNicknameUseCase {

    /** 1~10자, 다른 사람과 같아도 된다. 바뀐 프로필을 돌려준다 */
    MyProfile changeNickname(long userId, String nickname);
}
