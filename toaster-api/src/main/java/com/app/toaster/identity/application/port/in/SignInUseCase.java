package com.app.toaster.identity.application.port.in;

public interface SignInUseCase {

    SignInResult signIn(SignInCommand command);
}
