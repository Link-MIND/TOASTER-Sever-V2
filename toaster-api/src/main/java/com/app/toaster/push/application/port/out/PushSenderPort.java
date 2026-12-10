package com.app.toaster.push.application.port.out;

import java.util.Map;

public interface PushSenderPort {

    Result send(PushMessage message);

    /**
     * @param threadId 같은 값끼리 기기에서 묶어 보여준다 (iOS thread-id)
     * @param data     앱이 알림을 눌렀을 때 이동할 곳 (예: type, collectionId). 값은 문자열이어야 한다
     */
    record PushMessage(String token, String title, String body, String threadId, Map<String, String> data) {
    }

    enum Result {
        SENT,
        /** 앱을 지웠거나 토큰이 바뀌어 더 이상 보낼 수 없는 토큰 */
        INVALID_TOKEN,
        FAILED
    }
}
