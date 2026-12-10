package com.app.toaster.identity.application.port.in;

import com.app.toaster.identity.domain.SocialCredential;
import com.app.toaster.identity.domain.SocialProvider;

/**
 * 지금 로그인한 계정(주로 게스트)에 소셜 계정을 붙인다. 이후 그 소셜 계정으로 로그인하면 이 계정으로 들어온다.
 * <ul>
 *   <li>그 소셜 계정이 아직 토스터에 없으면 연결한다. 게스트였다면 닉네임을 소셜 닉네임으로 바꾼다.</li>
 *   <li>이미 이 계정에 연결돼 있으면 아무것도 하지 않는다.</li>
 *   <li>다른 토스터 계정에 연결돼 있으면 409 SOCIAL_ACCOUNT_IN_USE (계정 합치기는 아직 없다 → 클라이언트가 "그 계정으로 로그인" 을 안내).</li>
 *   <li>같은 종류(예: 카카오)의 다른 계정이 이미 붙어 있으면 409 PROVIDER_ALREADY_LINKED.</li>
 * </ul>
 */
public interface LinkSocialAccountUseCase {

    MyProfile link(long userId, SocialProvider provider, SocialCredential credential);
}
