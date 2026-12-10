package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.ReportReason;

/**
 * 멤버(보기 권한 포함)가 다른 사람이 올린 링크를 신고한다. 같은 사람의 두 번째 신고는 무시한다.
 * 서로 다른 {@code HIDE_THRESHOLD}명이 신고하면 아이템을 숨긴다(소프트 삭제 → 목록·동기화·알림에서 빠진다).
 * 방장은 신고와 상관없이 지울 수 있다. 신고 내용은 운영자가 DB({@code shared_item_reports})에서 본다.
 */
public interface ReportSharedItemUseCase {

    int HIDE_THRESHOLD = 3;

    ReportResult report(long userId, long collectionId, long itemId, ReportReason reason);

    /**
     * @param hidden 이번 신고로 숨겨졌는지
     */
    record ReportResult(boolean hidden) {
    }
}
