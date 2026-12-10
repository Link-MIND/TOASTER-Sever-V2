package com.app.toaster.link.adapter.out.persistence;

/**
 * 집계 쿼리 결과. 행이 없으면 sum 이 null 이라 래퍼 타입을 쓴다.
 */
record CountRow(Long collectionId, Long total, Long unread) {

    long totalOrZero() {
        return total == null ? 0 : total;
    }

    long unreadOrZero() {
        return unread == null ? 0 : unread;
    }
}
