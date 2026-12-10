package com.app.toaster.collection.application.port.out;

import java.time.Instant;

/**
 * 리워드 광고로 늘린 컬렉션 칸 수 (collection_slot_bonus).
 */
public interface CollectionQuotaPort {

    int bonusOf(long ownerId);

    void addBonus(long ownerId, int slots, Instant now);

    void deleteBonus(long ownerId);
}
