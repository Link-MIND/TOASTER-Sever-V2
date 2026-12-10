package com.app.toaster.share.application.port.in;

public interface AddSharedItemUseCase {

    /**
     * EDITOR 이상. 이미 있는 URL 이면 기존 아이템을 돌려주고, 탄 토스트였다면 다시 굽는다.
     */
    SharedItemView add(long userId, long collectionId, String url, String title);
}
