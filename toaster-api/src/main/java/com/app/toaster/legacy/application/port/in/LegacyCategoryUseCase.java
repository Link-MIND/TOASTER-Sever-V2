package com.app.toaster.legacy.application.port.in;

import com.app.toaster.legacy.application.port.in.LegacyUserUseCase.LegacyCategory;
import java.util.List;

/**
 * 구 앱의 클립(= v2 컬렉션) (/category/**).
 */
public interface LegacyCategoryUseCase {

    void create(long userId, String title);

    /**
     * 클립을 지워도 링크는 남는다 (레거시와 같음).
     */
    void delete(long userId, List<Long> categoryIds);

    Categories all(long userId);

    /**
     * @param categoryId 0 이면 전체 링크 (레거시 규칙). 아니면 그 클립을 연 것으로 친다 (최근 열어본 순 정렬)
     */
    CategoryLinks links(long userId, long categoryId, Filter filter);

    /**
     * @param newPriority 구 앱 화면의 위치. 1부터 센다 (0번 줄은 "전체" 고정 헤더)
     */
    void move(long userId, long categoryId, int newPriority);

    void rename(long userId, long categoryId, String title);

    Duplicated checkDuplicated(long userId, String title);

    enum Filter { ALL, READ, UNREAD }

    record Categories(long toastNumberInEntire, List<LegacyCategory> categories) {
    }

    /**
     * @param allToastNum 필터를 적용한 개수 (레거시 규칙)
     */
    record CategoryLinks(long allToastNum, List<LegacyToast> toastListDto) {
    }

    /**
     * 필드 이름의 오타(isDupicated)는 구 앱이 그대로 읽기 때문에 고치지 않는다.
     */
    record Duplicated(boolean isDupicated) {
    }
}
