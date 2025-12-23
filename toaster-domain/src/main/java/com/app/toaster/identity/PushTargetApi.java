package com.app.toaster.identity;

import java.util.List;
import java.util.Set;

/**
 * 다른 모듈(push)이 알림을 보낼 기기를 찾을 때 쓴다. 알림을 꺼 둔 기기와 토큰이 없는 기기는 빠진다.
 */
public interface PushTargetApi {

    List<PushTarget> findPushTargets(Set<Long> userIds);

    /**
     * 푸시 서버가 등록되지 않은 토큰이라고 답하면 지운다 (앱을 지웠거나 토큰이 바뀜).
     */
    void forgetPushToken(String pushToken);

    /**
     * @param platform IOS / ANDROID / MACOS
     */
    record PushTarget(long userId, String pushToken, String platform) {
    }
}
