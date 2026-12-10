package com.app.toaster.identity.application.port.in;

public record SignInResult(long userId, TokenPair tokens, boolean newUser) {
}
