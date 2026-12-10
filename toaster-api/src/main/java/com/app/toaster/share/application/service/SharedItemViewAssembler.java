package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.SharedItemView;
import com.app.toaster.share.application.port.out.ItemPreviewPort;
import com.app.toaster.share.application.port.out.ItemPreviewPort.ItemPreview;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.application.port.out.SharedItemPort.ReadStat;
import com.app.toaster.share.application.port.out.UserNicknamePort;
import com.app.toaster.share.domain.SharedItem;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 아이템 목록에 미리보기·닉네임·읽음 통계를 각각 한 번의 조회로 붙인다 (N+1 방지).
 */
@Component
class SharedItemViewAssembler {

    private final SharedItemPort itemPort;
    private final ItemPreviewPort previewPort;
    private final UserNicknamePort nicknamePort;

    SharedItemViewAssembler(SharedItemPort itemPort, ItemPreviewPort previewPort, UserNicknamePort nicknamePort) {
        this.itemPort = itemPort;
        this.previewPort = previewPort;
        this.nicknamePort = nicknamePort;
    }

    SharedItemView assemble(SharedItem item, long viewerId, Instant now) {
        return assemble(List.of(item), viewerId, now).getFirst();
    }

    List<SharedItemView> assemble(List<SharedItem> items, long viewerId, Instant now) {
        if (items.isEmpty()) {
            return List.of();
        }
        Map<String, ItemPreview> previews = previewPort.findByUrlHashes(
                items.stream().map(item -> item.url().hash()).collect(Collectors.toSet()));
        Map<Long, String> nicknames = nicknamePort.findNicknames(
                items.stream().map(SharedItem::addedBy).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, ReadStat> reads = itemPort.readStats(items.stream().map(SharedItem::id).toList(), viewerId);
        return items.stream()
                .map(item -> {
                    ReadStat stat = reads.getOrDefault(item.id(), ReadStat.NONE);
                    return new SharedItemView(item, previews.get(item.url().hash()),
                            item.addedBy() == null ? null : nicknames.get(item.addedBy()),
                            stat.readCount(), stat.readByMe(), item.isBurnt(now));
                })
                .toList();
    }
}
