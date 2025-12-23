package com.app.toaster.link.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.link.application.port.in.GetLinkUseCase;
import com.app.toaster.link.application.port.in.LinkView;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.LinkErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetLinkService implements GetLinkUseCase {

    private final LinkPort linkPort;
    private final LinkViewAssembler assembler;

    GetLinkService(LinkPort linkPort, LinkViewAssembler assembler) {
        this.linkPort = linkPort;
        this.assembler = assembler;
    }

    @Override
    @Transactional(readOnly = true)
    public LinkView getLink(long ownerId, long linkId) {
        return linkPort.findActive(ownerId, linkId)
                .map(assembler::assemble)
                .orElseThrow(() -> new BusinessException(LinkErrorCode.LINK_NOT_FOUND));
    }
}
