package com.app.toaster.legacy.application.port.in;

import java.util.List;

/**
 * 구 앱 홈의 "이주의 추천 사이트"(/sites), "이주의 링크"(/toast/week), 팝업(/api/v2/popup).
 *
 * <p>구 앱 사용자에게 웹(PWA)으로 옮기라고 알리는 창구는 추천 사이트·이주의 링크 카드다: 제목·이미지·링크를 서버가 정하고,
 * 누르면 구 앱 안 웹뷰로 링크를 연다. 팝업은 쓰지 않는다. 팝업의 제목·버튼 문구("1분 설문조사 참여하고 스타벅스 기프티콘 받기",
 * "참여하기")가 앱에 박혀 있어서 이전 안내를 띄우면 사용자를 속이게 된다.
 */
public interface LegacyNoticeUseCase {

    /**
     * 설정(toaster.legacy.notice)이 비어 있으면 빈 목록.
     */
    List<RecommendSite> recommendSites();

    List<WeekLink> weekLinks();

    /**
     * 항상 비어 있다 (위 이유).
     */
    Popups popups();

    /**
     * 팝업을 띄우지 않으므로 실제로는 불리지 않는다. 구 앱이 부르면 레거시 모양으로만 답한다.
     */
    Hidden hide(long popupId, long hideDays);

    /**
     * 구 앱은 siteTitle 과 siteUrl 을 카드에 보여준다 (siteSub 는 쓰지 않는다).
     */
    record RecommendSite(long siteId, String siteTitle, String siteSub, String siteImg, String siteUrl) {
    }

    record WeekLink(long linkId, String linkTitle, String linkImg, String linkUrl) {
    }

    record Popups(List<Object> popupList) {
    }

    /**
     * @param hideUntil yyyy-MM-dd
     */
    record Hidden(long popupId, String hideUntil) {
    }
}
