package com.app.toaster.reward.application.port.out;

/**
 * 보상을 실제로 적용하는 다른 모듈의 기능 (share / link / collection 공개 API).
 */
public interface RewardEffectPort {

    ToastState toastState(long userId, long collectionId, long itemId);

    boolean keepToastAlive(long userId, long collectionId, long itemId);

    long saveToastToMyLinks(long userId, long collectionId, long itemId);

    boolean canGrowCollectionLimit(long userId);

    int growCollectionLimit(long userId);

    enum ToastState { BURNT, TOASTING, SAVED }
}
