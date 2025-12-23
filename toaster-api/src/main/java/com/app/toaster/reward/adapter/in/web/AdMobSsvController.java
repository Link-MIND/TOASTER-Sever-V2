package com.app.toaster.reward.adapter.in.web;

import com.app.toaster.reward.application.port.in.VerifyAdMobRewardUseCase;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AdMob 서버가 부르는 SSV 콜백 (로그인 없음, 서명으로 확인). AdMob 콘솔의 보상형 광고 단위에 이 주소를 등록한다.
 * 서명은 쿼리 문자열 원문으로 검증하므로 파라미터를 바인딩하지 않고 그대로 넘긴다.
 */
@RestController
class AdMobSsvController {

    private final VerifyAdMobRewardUseCase verifyAdMobRewardUseCase;

    AdMobSsvController(VerifyAdMobRewardUseCase verifyAdMobRewardUseCase) {
        this.verifyAdMobRewardUseCase = verifyAdMobRewardUseCase;
    }

    @GetMapping("/api/v1/rewards/admob/ssv")
    ResponseEntity<Void> callback(HttpServletRequest request) {
        return verifyAdMobRewardUseCase.verify(request.getQueryString())
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
