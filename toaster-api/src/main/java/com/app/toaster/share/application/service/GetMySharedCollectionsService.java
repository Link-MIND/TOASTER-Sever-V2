package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.GetMySharedCollectionsUseCase;
import com.app.toaster.share.application.port.in.SharedCollectionSummary;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.SharedCollectionPort;
import com.app.toaster.share.domain.Member;
import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedCollection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetMySharedCollectionsService implements GetMySharedCollectionsUseCase {

    private final SharedCollectionPort collectionPort;
    private final MemberPort memberPort;

    GetMySharedCollectionsService(SharedCollectionPort collectionPort, MemberPort memberPort) {
        this.collectionPort = collectionPort;
        this.memberPort = memberPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SharedCollectionSummary> getMine(long userId) {
        Map<Long, MemberRole> myRoles = memberPort.findAllByUser(userId).stream()
                .collect(Collectors.toMap(Member::collectionId, Member::role));
        if (myRoles.isEmpty()) {
            return List.of();
        }
        Map<Long, Integer> memberCounts = memberPort.countByCollections(myRoles.keySet());
        return collectionPort.findAllActiveByIds(myRoles.keySet()).stream()
                .sorted(Comparator.comparing(SharedCollection::updatedAt).reversed())
                .map(c -> new SharedCollectionSummary(c, myRoles.get(c.id()), memberCounts.getOrDefault(c.id(), 0)))
                .toList();
    }
}
