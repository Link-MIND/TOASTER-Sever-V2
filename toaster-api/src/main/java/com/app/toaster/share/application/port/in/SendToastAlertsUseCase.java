package com.app.toaster.share.application.port.in;

public interface SendToastAlertsUseCase {

    /**
     * 보낼 때가 된 탈 토스트 알림을 찾아 컬렉션별로 묶어 보내라고 알린다(SharedToastAlert 이벤트). 같은 알림은 두 번 보내지 않는다.
     * 밤(한국 시간 21시~8시)에는 아무것도 하지 않아, 그 사이 생긴 알림은 아침 8시 이후 첫 실행 때 나간다.
     *
     * @return 발행한 알림(컬렉션·종류 묶음) 수
     */
    int sendDueAlerts();
}
