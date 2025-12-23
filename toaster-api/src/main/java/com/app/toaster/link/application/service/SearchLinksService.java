package com.app.toaster.link.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.link.application.port.in.SearchLinksUseCase;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SearchLinksService implements SearchLinksUseCase {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_KEYWORD_LENGTH = 100;

    private final LinkPort linkPort;
    private final LinkViewAssembler assembler;

    SearchLinksService(LinkPort linkPort, LinkViewAssembler assembler) {
        this.linkPort = linkPort;
        this.assembler = assembler;
    }

    @Override
    @Transactional(readOnly = true)
    public SearchResult search(SearchLinksQuery query) {
        String keyword = query.keyword() == null ? "" : query.keyword().strip();
        if (keyword.isEmpty() || keyword.length() > MAX_KEYWORD_LENGTH) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        int size = Math.clamp(query.size(), 1, MAX_PAGE_SIZE);
        // 다음 페이지 존재 여부를 알기 위해 하나 더 읽는다.
        List<Link> links = linkPort.search(query.ownerId(), keyword, query.cursor(), size + 1);
        boolean hasNext = links.size() > size;
        List<Link> page = hasNext ? links.subList(0, size) : links;
        Long nextCursor = hasNext ? page.getLast().id() : null;
        return new SearchResult(assembler.assemble(page), nextCursor);
    }
}
