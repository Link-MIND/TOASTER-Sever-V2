package com.app.toaster.share.application.port.in;

import com.app.toaster.share.application.port.out.ItemPreviewPort.ItemPreview;
import com.app.toaster.share.domain.SharedItem;

/**
 * @param preview         아직 가져오지 못했으면 null
 * @param addedByNickname 올린 사람이 탈퇴했으면 null
 * @param readCount       읽은 멤버 수 (올린 사람 포함)
 */
public record SharedItemView(
        SharedItem item,
        ItemPreview preview,
        String addedByNickname,
        long readCount,
        boolean readByMe,
        boolean burnt
) {

    public String displayTitle() {
        if (item.title() != null) {
            return item.title();
        }
        if (preview != null && preview.title() != null) {
            return preview.title();
        }
        return item.url().host();
    }
}
