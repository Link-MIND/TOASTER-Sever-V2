package com.app.toaster.identity;

import java.util.Map;
import java.util.Set;

/**
 * 다른 모듈이 사용자 표시 정보(닉네임)를 조회할 때 쓴다. 없는(탈퇴한) 사용자는 결과에서 빠진다.
 */
public interface UserProfileApi {

    Map<Long, String> findNicknames(Set<Long> userIds);
}
