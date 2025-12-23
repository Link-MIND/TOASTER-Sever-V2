package com.app.toaster.push.application.port.in;

import com.app.toaster.share.SharedToastAlert;

public interface SendSharedToastAlertUseCase {

    /**
     * 받는 사람마다 알림을 켜 둔 기기로 보낸다. 실패한 기기는 건너뛰고(재시도하지 않는다) 등록이 풀린 토큰은 지운다.
     */
    void send(SharedToastAlert alert);
}
