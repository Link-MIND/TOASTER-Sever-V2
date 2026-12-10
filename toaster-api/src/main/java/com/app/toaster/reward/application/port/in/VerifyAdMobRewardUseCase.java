package com.app.toaster.reward.application.port.in;

public interface VerifyAdMobRewardUseCase {

    /**
     * AdMob 서버 검증(SSV) 콜백. 서명이 맞으면 해당 티켓을 "광고 시청 완료" 로 바꾼다.
     *
     * @param rawQuery 요청의 쿼리 문자열 그대로 (서명은 인코딩된 원문에 대해 계산된다)
     * @return 서명이 맞으면 true. 티켓이 없거나(콘솔의 테스트 요청 등) 이미 처리됐어도 서명만 맞으면 true
     */
    boolean verify(String rawQuery);
}
