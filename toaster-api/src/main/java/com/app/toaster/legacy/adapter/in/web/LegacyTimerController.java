package com.app.toaster.legacy.adapter.in.web;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 구 앱의 타이머 탭. 리마인드 타이머는 v2 에서 없앤 기능이라 다루는 데이터가 없어 유스케이스도 없다.
 * 탭을 열면 빈 목록을 보여주고(구 앱 ResponseGetTimerPageDto 와 같은 필드), 만들기·수정·삭제는 410 으로 거절한다.
 * 구 앱(Toaster_Android v1.2.1 TimerService)이 부르는 경로: GET /timer/main, POST /timer,
 * PATCH /timer/datetime/{id}, PATCH /timer/alarm/{id}, DELETE /timer/{id}.
 */
@RestController
class LegacyTimerController {

    @GetMapping("/timer/main")
    LegacyResponse<TimerPage> page() {
        return LegacyResponse.ok("타이머 페이지 조회 성공", new TimerPage(List.of(), List.of()));
    }

    @RequestMapping(
            path = {"/timer", "/timer/{timerId}", "/timer/datetime/{timerId}", "/timer/alarm/{timerId}"},
            method = {RequestMethod.POST, RequestMethod.PATCH, RequestMethod.DELETE})
    @ResponseStatus(HttpStatus.GONE)
    LegacyResponse<Void> removed() {
        return LegacyResponse.gone("리마인드 타이머는 종료된 기능입니다.");
    }

    /** 타이머가 없으므로 원소 타입은 쓰이지 않는다 */
    record TimerPage(List<Object> completedTimerList, List<Object> waitingTimerList) {
    }
}
