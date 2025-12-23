package com.app.toaster.identity.domain;

import java.util.List;

/**
 * 탈퇴로 지운 소셜 계정들 (identity 내부 이벤트). 커밋된 뒤 소셜 제공자 쪽 연결을 끊는 데 쓴다.
 */
public record SocialAccountsRemoved(long userId, List<SocialAccount> accounts) {

    public SocialAccountsRemoved {
        accounts = List.copyOf(accounts);
    }
}
