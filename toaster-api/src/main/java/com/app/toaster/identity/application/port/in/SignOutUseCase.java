package com.app.toaster.identity.application.port.in;

public interface SignOutUseCase {

    void signOut(long userId, long deviceId);
}
