package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.share.application.port.in.ReportSharedItemUseCase;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.application.port.out.SharedItemReportPort;
import com.app.toaster.share.domain.ReportReason;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedItem;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ReportSharedItemService implements ReportSharedItemUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReportSharedItemService.class);

    private final MemberAccess memberAccess;
    private final SharedItemPort itemPort;
    private final SharedItemReportPort reportPort;
    private final Clock clock;

    ReportSharedItemService(MemberAccess memberAccess, SharedItemPort itemPort, SharedItemReportPort reportPort,
                            Clock clock) {
        this.memberAccess = memberAccess;
        this.itemPort = itemPort;
        this.reportPort = reportPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ReportResult report(long userId, long collectionId, long itemId, ReportReason reason) {
        memberAccess.require(userId, collectionId);
        SharedItem item = itemPort.findActive(collectionId, itemId)
                .orElseThrow(() -> new BusinessException(ShareErrorCode.ITEM_NOT_FOUND));
        if (Objects.equals(item.addedBy(), userId)) {
            throw new BusinessException(ShareErrorCode.CANNOT_REPORT_OWN_ITEM);
        }
        Instant now = Instant.now(clock);
        if (!reportPort.add(itemId, userId, reason, now)) {
            return new ReportResult(false);
        }
        int reporters = reportPort.countReporters(itemId);
        // 운영자가 찾아볼 수 있게 남긴다 (URL 같은 내용은 로그에 쓰지 않는다)
        log.warn("공용 아이템 신고 collectionId={} itemId={} reason={} reporters={}", collectionId, itemId, reason, reporters);
        if (reporters < HIDE_THRESHOLD) {
            return new ReportResult(false);
        }
        itemPort.save(item.delete(now));
        log.warn("신고 {}명이 넘어 공용 아이템을 숨김 collectionId={} itemId={}", reporters, collectionId, itemId);
        return new ReportResult(true);
    }
}
