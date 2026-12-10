package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase.WeeklyLinkStats;
import java.time.DateTimeException;
import java.time.ZoneId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 이번 주(월요일 0시부터) 저장한 링크 수와 읽은 링크 수.
 */
@RestController
class GetWeeklyLinkStatsController {

    private final GetWeeklyLinkStatsUseCase getWeeklyLinkStatsUseCase;

    GetWeeklyLinkStatsController(GetWeeklyLinkStatsUseCase getWeeklyLinkStatsUseCase) {
        this.getWeeklyLinkStatsUseCase = getWeeklyLinkStatsUseCase;
    }

    /**
     * @param timezone 기기의 IANA 시간대 (예: Asia/Seoul). 주의 시작을 정한다
     */
    @GetMapping("/api/v1/links/weekly-stats")
    WeeklyLinkStats getWeeklyStats(@CurrentUser AuthUser user,
                                   @RequestParam(defaultValue = "Asia/Seoul") String timezone) {
        return getWeeklyLinkStatsUseCase.getWeeklyStats(user.userId(), toZone(timezone));
    }

    private static ZoneId toZone(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (DateTimeException e) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
    }
}
