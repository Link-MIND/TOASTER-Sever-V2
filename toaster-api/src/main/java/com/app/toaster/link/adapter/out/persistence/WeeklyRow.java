package com.app.toaster.link.adapter.out.persistence;

/**
 * 기간 집계 결과. 행이 없으면 sum 이 null 이라 래퍼 타입을 쓴다.
 */
record WeeklyRow(Long saved, Long read) {

    long savedOrZero() {
        return saved == null ? 0 : saved;
    }

    long readOrZero() {
        return read == null ? 0 : read;
    }
}
