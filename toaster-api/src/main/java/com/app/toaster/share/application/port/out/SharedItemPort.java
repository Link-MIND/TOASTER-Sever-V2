package com.app.toaster.share.application.port.out;

import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.share.domain.SharedItem;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface SharedItemPort {

    Optional<SharedItem> findActive(long collectionId, long itemId);

    Optional<SharedItem> findActiveByUrlHash(long collectionId, String urlHash);

    long countActive(long collectionId);

    /**
     * id 내림차순. burnt 로 살아있는 토스트 / 탄 토스트를 나눈다 (now 기준).
     */
    List<SharedItem> findPage(long collectionId, Long cursor, int size, boolean burnt, Instant now);

    List<SharedItem> findChangedSince(long collectionId, SyncCursor since, int size);

    SharedItem save(SharedItem item);

    Map<Long, ReadStat> readStats(Collection<Long> itemIds, long userId);

    /**
     * 이미 읽었으면 아무것도 하지 않는다.
     */
    void recordRead(long itemId, long userId, Instant now);

    /**
     * 탈퇴한 사용자가 올린 아이템의 작성자 표시를 지우고, 읽음 기록을 삭제한다.
     */
    void forgetUser(long userId, Instant now);

    record ReadStat(long readCount, boolean readByMe) {

        public static final ReadStat NONE = new ReadStat(0, false);
    }
}
