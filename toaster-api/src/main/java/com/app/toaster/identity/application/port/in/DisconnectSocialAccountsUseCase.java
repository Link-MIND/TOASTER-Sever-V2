package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.SocialAccount;
import java.util.List;

/**
 * 탈퇴한 사용자의 소셜 계정을 제공자 쪽에서도 끊는다 (카카오 연결 끊기 등).
 * 탈퇴가 커밋된 뒤 부르며, 실패해도 예외를 던지지 않는다 (탈퇴는 이미 끝났다).
 */
public interface DisconnectSocialAccountsUseCase {

    void disconnect(List<SocialAccount> accounts);
}
