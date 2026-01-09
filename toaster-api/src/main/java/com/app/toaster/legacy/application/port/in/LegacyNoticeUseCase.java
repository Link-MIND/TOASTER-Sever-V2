package com.app.toaster.legacy.application.port.in;

import java.util.List;

/**
 * 구 앱 홈의 "이주의 추천 사이트"(/sites), "이주의 링크"(/toast/week), 팝업(/api/v2/popup).
 *
 * <p>추천 사이트·이주의 링크는 레거시처럼 DB 에 넣어 둔 내용을 보여준다 ({@code LegacyHomeCardPort}, V9). 비어 있으면 카드 없이.
 * 구 Android 사용자에게 웹(PWA)으로 옮기라고 알리는 창구는 이주의 링크 맨 앞 카드다: 누르면 구 앱 안 웹뷰로 연다. 팝업은 쓰지 않는다. 팝업의 제목·버튼 문구("1분 설문조사 참여하고 스타벅스 기프티콘 받기",
 * "참여하기")가 앱에 박혀 있어서 이전 안내를 띄우면 사용자를 속이게 된다.
 */
public interface LegacyNoticeUseCase {

    /**
     * DB 의 추천 사이트 전부 (id 순).
     */
    List<RecommendSite> recommendSites();

    /**
     * DB 의 링크 중 이번 주(한국 시간 월요일 시작) 3개 (id 순으로 돌아가며). 모두에게 같고 매주 다음 3개로 넘어간다.
     *
     * @param iosApp 구 iOS 앱이면 웹 이전 안내를 넣지 않는다 (iOS 는 앱 업데이트로 옮긴다). 구 Android 앱이면
     *               설정(toaster.legacy.notice)이 있을 때 안내 카드를 맨 앞에 넣는다
     */
    List<WeekLink> weekLinks(boolean iosApp);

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
