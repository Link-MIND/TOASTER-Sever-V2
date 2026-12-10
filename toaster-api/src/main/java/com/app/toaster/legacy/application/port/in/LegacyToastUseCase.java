package com.app.toaster.legacy.application.port.in;

import java.util.List;

/**
 * 구 앱의 링크(토스트) (/toast/**). 공유 시트로 저장한 링크도 여기로 들어와 v2 에 바로 저장된다.
 */
public interface LegacyToastUseCase {

    /**
     * @param categoryId null 또는 0 이하면 미분류
     */
    void save(long userId, String linkUrl, Long categoryId);

    ReadStatus changeReadStatus(long userId, long toastId, boolean read);

    void delete(long userId, long toastId);

    ModifiedTitle rename(long userId, long toastId, String title);

    /**
     * 구 앱의 "클립 이동". 여러 컬렉션에 담겨 있었어도 이 클립 하나로 옮긴다. 0 이하면 미분류.
     */
    ModifiedCategory move(long userId, long toastId, long categoryId);

    /**
     * 최근 저장한 3개.
     */
    List<LegacyToast> recentlySaved(long userId);

    record ReadStatus(boolean isRead) {
    }

    record ModifiedTitle(String updatedTitle) {
    }

    record ModifiedCategory(long categoryId) {
    }
}
