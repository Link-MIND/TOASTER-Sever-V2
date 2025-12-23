package com.app.toaster.reward.adapter.out.module;

import com.app.toaster.collection.CollectionApi;
import com.app.toaster.link.LinkSaveApi;
import com.app.toaster.reward.application.port.out.RewardEffectPort;
import com.app.toaster.share.SharedToastRewardApi;
import com.app.toaster.share.SharedToastRewardApi.ToastLink;
import org.springframework.stereotype.Component;

@Component
class RewardEffectAdapter implements RewardEffectPort {

    private final SharedToastRewardApi sharedToastRewardApi;
    private final LinkSaveApi linkSaveApi;
    private final CollectionApi collectionApi;

    RewardEffectAdapter(SharedToastRewardApi sharedToastRewardApi, LinkSaveApi linkSaveApi, CollectionApi collectionApi) {
        this.sharedToastRewardApi = sharedToastRewardApi;
        this.linkSaveApi = linkSaveApi;
        this.collectionApi = collectionApi;
    }

    @Override
    public ToastState toastState(long userId, long collectionId, long itemId) {
        return ToastState.valueOf(sharedToastRewardApi.state(userId, collectionId, itemId).name());
    }

    @Override
    public boolean keepToastAlive(long userId, long collectionId, long itemId) {
        return sharedToastRewardApi.keepAlive(userId, collectionId, itemId);
    }

    @Override
    public long saveToastToMyLinks(long userId, long collectionId, long itemId) {
        ToastLink toast = sharedToastRewardApi.toastLink(userId, collectionId, itemId);
        return linkSaveApi.save(userId, toast.url(), toast.title());
    }

    @Override
    public boolean canGrowCollectionLimit(long userId) {
        return collectionApi.quota(userId).canGrowByReward();
    }

    @Override
    public int growCollectionLimit(long userId) {
        return collectionApi.grantRewardSlots(userId).limit();
    }
}
