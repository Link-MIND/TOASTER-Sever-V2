package com.app.toaster.collection;

import java.util.Set;

/**
 * collection 모듈이 다른 모듈에 공개하는 조회 API.
 */
public interface CollectionApi {

    /**
     * ids 중 ownerId 소유이고 삭제되지 않은 컬렉션 id 만 돌려준다.
     */
    Set<Long> findOwnedActiveIds(long ownerId, Set<Long> ids);

    Quota quota(long ownerId);

    /**
     * 리워드 광고 보상: 한도를 {@code SLOTS_PER_REWARD} 칸 늘린다 (최대 한도를 넘지 않는다).
     */
    Quota grantRewardSlots(long ownerId);

    /**
     * @param used  지금 가진 컬렉션 수 (한도보다 많을 수 있다: 한도가 생기기 전 사용자)
     * @param limit 지금 만들 수 있는 최대 개수
     * @param max   광고로 늘려도 넘을 수 없는 한도
     */
    record Quota(int used, int limit, int max) {

        public boolean canGrowByReward() {
            return limit < max;
        }
    }
}
