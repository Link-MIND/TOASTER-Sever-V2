package com.app.toaster.legacy.application.port.in;

import java.util.List;

/**
 * 구 앱의 홈·마이페이지·설정 (/user/main, /user/my-page, /user/settings, /user/notification).
 */
public interface LegacyUserUseCase {

    MainPage mainPage(long userId);

    MyPage myPage(long userId);

    Settings settings(long userId);

    /**
     * v2 는 아직 푸시를 보내지 않아 저장하지 않고 요청 값을 그대로 돌려준다.
     */
    PushAllowed changePushAllowed(long userId, boolean allowed);

    /**
     * @param mainCategoryListDto 컬렉션이 4개 미만이면 전부, 아니면 최근 열어본 3개 (레거시 규칙)
     */
    record MainPage(String nickname, long readToastNum, long allToastNum, List<LegacyCategory> mainCategoryListDto) {
    }

    /**
     * @param thisWeekendRead  이번 주(월요일 0시, 한국 시간)부터 읽은 수. 레거시 필드 이름 그대로
     * @param thisWeekendSaved 이번 주부터 저장한 수
     */
    record MyPage(String nickname, String profile, long allReadToast, long thisWeekendRead, long thisWeekendSaved) {
    }

    record Settings(String nickname, boolean fcmIsAllowed) {
    }

    record PushAllowed(boolean isAllowed) {
    }

    record LegacyCategory(long categoryId, String categoryTitle, long toastNum) {
    }
}
