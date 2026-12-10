package com.app.toaster.identity.application.port.in;

public interface ReissueTokenUseCase {

    TokenPair reissue(String refreshToken);
}
