package com.app.toaster.identity;

import java.util.Map;
import java.util.Set;

/**
 * 다른 모듈이 사용자 표시 정보(닉네임)를 조회할 때 쓴다. 없는(탈퇴한) 사용자는 결과에서 빠진다.
 */
public interface UserProfileApi {

    Map<Long, String> findNicknames(Set<Long> userIds);

    /**
     * 로그인 없이 시작해 소셜 계정이 하나도 없는 사용자. 다른 사람에게 퍼지는 일(공용 컬렉션 만들기·초대·링크 올리기)은
     * 버리기 쉬운 계정으로 하지 못하게 할 때 쓴다.
     */
    boolean isGuest(long userId);
}
