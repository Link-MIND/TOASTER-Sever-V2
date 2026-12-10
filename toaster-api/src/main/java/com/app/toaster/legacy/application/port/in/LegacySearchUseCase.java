package com.app.toaster.legacy.application.port.in;

import java.util.List;
import java.util.Optional;

/**
 * 구 앱의 홈 검색 (/main/search). 링크와 클립을 한 번에 찾는다.
 */
public interface LegacySearchUseCase {

    /**
     * @return 아무것도 없으면 empty (구 앱은 이때 code 204 응답을 받는다)
     */
    Optional<SearchResult> search(long userId, String query);

    record SearchResult(String keyword, List<LegacyToast> toasts, List<FoundCategory> categories) {
    }

    /**
     * 검색 결과의 클립만 제목 필드 이름이 title 이다 (레거시 그대로).
     */
    record FoundCategory(long categoryId, String title, long toastNum) {
    }
}
