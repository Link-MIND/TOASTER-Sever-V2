package com.app.toaster.identity.application.port.in;

public interface GetMyProfileUseCase {

    MyProfile getMyProfile(long userId);
}
