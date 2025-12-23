package com.app.toaster.share.application.port.out;

import com.app.toaster.share.SharedToastAlert.Kind;
import java.time.Instant;
import java.util.List;

public interface ToastAlertPort {

    /**
     * 아무도 안 읽었고(first_read_at IS NULL) burns_at 이 (from, to] 이며 아직 이 종류 알림을 보내지 않은 토스트.
     * 삭제된 토스트·컬렉션은 빠진다. 컬렉션, burns_at 순.
     */
    List<DueToast> findDue(Kind kind, Instant from, Instant to);

    void markSent(Kind kind, List<DueToast> toasts, Instant now);

    /**
     * burns_at 이 cutoff 보다 이른 발송 기록을 지운다. 알림은 burns_at 앞뒤 하루 안에만 나가므로 그보다 오래된 기록은 쓰이지 않는다.
     *
     * @return 지운 수
     */
    int deleteBurnedBefore(Instant cutoff);

    /**
     * @param title   올린 사람이 붙인 제목. 없으면 null
     * @param addedBy 올린 사람. 탈퇴했으면 null
     */
    record DueToast(long itemId, long collectionId, String collectionTitle, String title, String url,
                    Long addedBy, Instant burnsAt) {
    }
}
