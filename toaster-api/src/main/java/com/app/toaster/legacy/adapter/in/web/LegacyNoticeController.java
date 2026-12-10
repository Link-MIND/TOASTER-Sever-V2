package com.app.toaster.legacy.adapter.in.web;

import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.Hidden;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.Popups;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.RecommendSite;
import com.app.toaster.legacy.application.port.in.LegacyNoticeUseCase.WeekLink;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 구 앱 홈에서 서버가 내용을 정하는 영역들. 웹 이전 안내를 여기에 싣는다 (LegacyNoticeUseCase 참고).
 */
@RestController
class LegacyNoticeController {

    private final LegacyNoticeUseCase legacyNoticeUseCase;

    LegacyNoticeController(LegacyNoticeUseCase legacyNoticeUseCase) {
        this.legacyNoticeUseCase = legacyNoticeUseCase;
    }

    @GetMapping("/sites")
    LegacyResponse<List<RecommendSite>> recommendSites() {
        return LegacyResponse.ok("설정 페이지 조회 성공", legacyNoticeUseCase.recommendSites());
    }

    /**
     * 구 iOS 앱은 {@code TOASTER-iOS/1.2.1 (TeamLinkMIND.TOASTER-iOS; ...) Alamofire/...}, 구 Android 앱은 OkHttp 기본값을 보낸다.
     */
    @GetMapping("/toast/week")
    LegacyResponse<List<WeekLink>> weekLinks(@RequestHeader(value = HttpHeaders.USER_AGENT, required = false) String userAgent) {
        boolean iosApp = userAgent != null && userAgent.contains("TOASTER-iOS");
        return LegacyResponse.ok("이주의 링크 조회 성공", legacyNoticeUseCase.weekLinks(iosApp));
    }

    @GetMapping("/api/v2/popup")
    LegacyResponse<Popups> popups() {
        return LegacyResponse.ok("팝업 정보 조회 성공", legacyNoticeUseCase.popups());
    }

    @PatchMapping("/api/v2/popup")
    LegacyResponse<Hidden> hide(@Valid @RequestBody HideRequest request) {
        return LegacyResponse.ok("팝업 데이터 수정 성공", legacyNoticeUseCase.hide(request.popupId(), request.hideDate()));
    }

    record HideRequest(@NotNull Long popupId, @NotNull Long hideDate) {
    }
}
