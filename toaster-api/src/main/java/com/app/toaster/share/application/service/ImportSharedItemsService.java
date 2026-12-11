package com.app.toaster.share.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.url.LinkUrl;
import com.app.toaster.share.application.port.in.ImportSharedItemsUseCase;
import com.app.toaster.share.application.port.out.ItemPreviewPort;
import com.app.toaster.share.application.port.out.OwnedLinkPort;
import com.app.toaster.share.application.port.out.OwnedLinkPort.OwnedLink;
import com.app.toaster.share.application.port.out.SharedItemPort;
import com.app.toaster.share.domain.ShareErrorCode;
import com.app.toaster.share.domain.SharedCollection;
import com.app.toaster.share.domain.SharedItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
class ImportSharedItemsService implements ImportSharedItemsUseCase {

    private final MemberAccess memberAccess;
    private final OwnedLinkPort ownedLinkPort;
    private final SharedItemPort itemPort;
    private final ItemPreviewPort previewPort;
    private final SpreadGuard spreadGuard;
    private final Clock clock;

    ImportSharedItemsService(MemberAccess memberAccess, OwnedLinkPort ownedLinkPort, SharedItemPort itemPort,
                             ItemPreviewPort previewPort, SpreadGuard spreadGuard, Clock clock) {
        this.memberAccess = memberAccess;
        this.ownedLinkPort = ownedLinkPort;
        this.itemPort = itemPort;
        this.previewPort = previewPort;
        this.spreadGuard = spreadGuard;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ImportResult importLinks(long userId, long collectionId, List<Long> linkIds) {
        memberAccess.requireEditor(userId, collectionId);
        spreadGuard.requireSocialAccount(userId);
        Set<Long> requested = new HashSet<>(linkIds);
        List<OwnedLink> owned = ownedLinkPort.findOwnedActive(userId, requested);
        int skipped = requested.size() - owned.size();

        // 같은 URL 을 두 번 고른 경우 하나만 (요청 순서대로)
        Map<String, OwnedLink> byUrlHash = new LinkedHashMap<>();
        Map<Long, Integer> order = new LinkedHashMap<>();
        for (int i = 0; i < linkIds.size(); i++) {
            order.putIfAbsent(linkIds.get(i), i);
        }
        owned.stream()
                .sorted((a, b) -> Integer.compare(order.get(a.id()), order.get(b.id())))
                .forEach(link -> byUrlHash.putIfAbsent(new LinkUrl(link.url()).hash(), link));
        int duplicates = owned.size() - byUrlHash.size();
        if (byUrlHash.isEmpty()) {
            return new ImportResult(0, 0, duplicates, skipped);
        }

        Map<String, SharedItem> existing = new LinkedHashMap<>();
        for (String hash : byUrlHash.keySet()) {
            Optional<SharedItem> found = itemPort.findActiveByUrlHash(collectionId, hash);
            found.ifPresent(item -> existing.put(hash, item));
        }
        int newCount = byUrlHash.size() - existing.size();
        if (newCount > 0 && itemPort.countActive(collectionId) + newCount > SharedCollection.MAX_ITEMS) {
            throw new BusinessException(ShareErrorCode.ITEM_LIMIT_EXCEEDED);
        }
        // 넣는 링크 모두를 한 시간 한도에서 센다 (하나씩 올리기와 같게). 모자라면 하나도 넣지 않는다
        spreadGuard.acquireItemAdds(userId, byUrlHash.size());

        Instant now = Instant.now(clock);
        int added = 0;
        int rekindled = 0;
        int unchanged = duplicates;
        for (Map.Entry<String, OwnedLink> entry : byUrlHash.entrySet()) {
            SharedItem current = existing.get(entry.getKey());
            if (current != null) {
                SharedItem again = current.rekindle(now);
                if (again == current) {
                    unchanged++;
                } else {
                    itemPort.save(again);
                    rekindled++;
                }
                continue;
            }
            LinkUrl url = new LinkUrl(entry.getValue().url());
            itemPort.save(SharedItem.add(collectionId, url, entry.getValue().title(), userId, now));
            previewPort.requestRefresh(url.value());
            added++;
        }
        return new ImportResult(added, rekindled, unchanged, skipped);
    }
}
