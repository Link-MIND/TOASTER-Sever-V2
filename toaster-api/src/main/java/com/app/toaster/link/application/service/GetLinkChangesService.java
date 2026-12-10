package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.GetLinkChangesUseCase;
import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetLinkChangesService implements GetLinkChangesUseCase {

    private static final int MAX_PAGE_SIZE = 500;

    private final LinkPort linkPort;
    private final LinkViewAssembler assembler;

    GetLinkChangesService(LinkPort linkPort, LinkViewAssembler assembler) {
        this.linkPort = linkPort;
        this.assembler = assembler;
    }

    @Override
    @Transactional(readOnly = true)
    public LinkChanges getChanges(long ownerId, SyncCursor since, int size) {
        int limit = Math.clamp(size, 1, MAX_PAGE_SIZE);
        List<Link> links = linkPort.findChangedSince(ownerId, since, limit + 1);
        boolean hasMore = links.size() > limit;
        List<Link> page = hasMore ? links.subList(0, limit) : links;
        SyncCursor next = page.isEmpty() ? since : new SyncCursor(page.getLast().updatedAt(), page.getLast().id());
        return new LinkChanges(assembler.assemble(page), next, hasMore);
    }
}
