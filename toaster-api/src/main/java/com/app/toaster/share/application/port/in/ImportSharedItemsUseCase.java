package com.app.toaster.share.application.port.in;

import java.util.List;

public interface ImportSharedItemsUseCase {

    /** 한 번에 넣을 수 있는 링크 수 = 한 시간 한도 ({@code SpreadGuard}) */
    int MAX_LINKS_PER_REQUEST = 30;

    /**
     * 내 개인 링크를 공용 컬렉션에 복사해 넣는다 (개인 링크는 그대로). EDITOR 이상, 게스트는 안 된다.
     * 이미 있는 URL 은 새로 만들지 않고, 탄 토스트였다면 다시 굽는다 (링크 올리기와 같은 규칙).
     * 이번 한 시간에 넣을 수 있는 수보다 많으면 하나도 넣지 않는다 → 429 IMPORT_LIMIT_EXCEEDED + remaining.
     */
    ImportResult importLinks(long userId, long collectionId, List<Long> linkIds);

    /**
     * @param added     새로 넣은 링크 수
     * @param rekindled 이미 있던 탄 토스트를 다시 구운 수
     * @param unchanged 이미 있어서 그대로 둔 수 (같은 URL 이 두 번 골라진 것 포함)
     * @param skipped   내 링크가 아니거나 지워져서 넣지 않은 수
     */
    record ImportResult(int added, int rekindled, int unchanged, int skipped) {
    }
}
