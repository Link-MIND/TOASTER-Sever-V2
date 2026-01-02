package com.app.toaster.share.application.port.out;

import com.app.toaster.share.domain.ReportReason;
import java.time.Instant;

public interface SharedItemReportPort {

    /**
     * @return 새로 남겼으면 true, 이미 같은 사람이 신고했으면 false
     */
    boolean add(long itemId, long reporterId, ReportReason reason, Instant now);

    int countReporters(long itemId);

    void deleteAllByReporter(long reporterId);
}
