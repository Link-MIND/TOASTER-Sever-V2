package com.app.toaster.reward.domain;

public enum RewardAction {
    /** 탄 공용 토스트를 지금부터 7일 다시 */
    REVIVE_BURNT_TOAST,
    /** 아직 안 탄(아무도 안 읽은) 공용 토스트를 지금부터 7일 다시 */
    EXTEND_TOAST,
    /** 공용 토스트를 내 링크로 가져오기 */
    SAVE_TOAST_TO_MY_LINKS,
    /** 컬렉션 한도 +5 */
    ADD_COLLECTION_SLOTS;

    /** 공용 컬렉션의 토스트(collectionId, itemId)가 대상인지 */
    public boolean targetsToast() {
        return this != ADD_COLLECTION_SLOTS;
    }
}
