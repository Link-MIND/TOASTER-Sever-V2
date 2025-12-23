package com.app.toaster.link.application.service;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.link.application.port.in.LinkView;
import com.app.toaster.link.application.port.in.SaveLinkCommand;
import com.app.toaster.link.application.port.in.SaveLinkUseCase;
import com.app.toaster.link.application.port.out.CollectionOwnershipPort;
import com.app.toaster.link.application.port.out.LinkPort;
import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkErrorCode;
import com.app.toaster.link.domain.LinkSaved;
import com.app.toaster.common.url.LinkUrl;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SaveLinkService implements SaveLinkUseCase {

    private final LinkPort linkPort;
    private final CollectionOwnershipPort collectionOwnershipPort;
    private final LinkViewAssembler assembler;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    SaveLinkService(LinkPort linkPort, CollectionOwnershipPort collectionOwnershipPort, LinkViewAssembler assembler,
                    ApplicationEventPublisher events, Clock clock) {
        this.linkPort = linkPort;
        this.collectionOwnershipPort = collectionOwnershipPort;
        this.assembler = assembler;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public LinkView save(SaveLinkCommand command) {
        LinkUrl url = new LinkUrl(command.url());
        if (!collectionOwnershipPort.ownsAll(command.ownerId(), command.collectionIds())) {
            throw new BusinessException(LinkErrorCode.COLLECTION_NOT_FOUND);
        }
        Instant now = Instant.now(clock);
        return linkPort.findActiveByUrlHash(command.ownerId(), url.hash())
                .map(existing -> assembler.assemble(addCollections(existing, command.collectionIds(), now)))
                .orElseGet(() -> {
                    Link saved = linkPort.save(
                            Link.save(command.ownerId(), url, command.title(), command.collectionIds(), now));
                    events.publishEvent(new LinkSaved(saved.id(), saved.url().value()));
                    return new LinkView(saved, null);
                });
    }

    private Link addCollections(Link existing, Set<Long> collectionIds, Instant now) {
        Set<Long> merged = new HashSet<>(existing.collectionIds());
        merged.addAll(collectionIds);
        Link assigned = existing.assignTo(merged, now);
        return assigned == existing ? existing : linkPort.save(assigned);
    }
}
