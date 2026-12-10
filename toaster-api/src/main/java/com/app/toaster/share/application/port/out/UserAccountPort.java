package com.app.toaster.share.application.port.out;

public interface UserAccountPort {

    /**
     * 소셜 계정이 없는 게스트인지 (identity 에 묻는다).
     */
    boolean isGuest(long userId);
}
