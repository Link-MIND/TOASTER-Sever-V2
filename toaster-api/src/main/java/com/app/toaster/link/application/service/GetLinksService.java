package com.app.toaster.link.application.service;

import com.app.toaster.link.application.port.in.GetLinksUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetLinksService implements GetLinksUseCase {

    private static final int MAX_PAGE_SIZE = 100;

    private final LinkPort linkPort;
    private final LinkViewAssembler assembler;

    GetLinksService(LinkPort linkPort, LinkViewAssembler assembler) {
        this.linkPort = linkPort;
        this.assembler = assembler;
    }

    @Override
    @Transactional(readOnly = true)
    public LinkPage getLinks(GetLinksQuery query) {
        int size = Math.clamp(query.size(), 1, MAX_PAGE_SIZE);
        // 다음 페이지 존재 여부를 알기 위해 하나 더 읽는다.
        List<Link> links = linkPort.findActivePage(
                query.ownerId(), query.cursor(), size + 1, query.read(), query.collection());
        boolean hasNext = links.size() > size;
        List<Link> page = hasNext ? links.subList(0, size) : links;
        Long nextCursor = hasNext ? page.getLast().id() : null;
        return new LinkPage(assembler.assemble(page), nextCursor);
    }
}
