package com.app.toaster.link.adapter.out.persistence;

import com.app.toaster.link.application.port.out.LinkPreviewPort;
import com.app.toaster.link.domain.LinkPreview;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
class LinkPreviewPersistenceAdapter implements LinkPreviewPort {

    private final LinkPreviewJpaRepository repository;

    LinkPreviewPersistenceAdapter(LinkPreviewJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<LinkPreview> findByUrlHash(String urlHash) {
        return repository.findById(urlHash).map(LinkPreviewJpaEntity::toDomain);
    }

    @Override
    public Map<String, LinkPreview> findAllByUrlHashes(Collection<String> urlHashes) {
        if (urlHashes.isEmpty()) {
            return Map.of();
        }
        return repository.findAllById(urlHashes).stream()
                .collect(Collectors.toMap(LinkPreviewJpaEntity::urlHash, LinkPreviewJpaEntity::toDomain,
                        (a, b) -> a));
    }

    @Override
    public void save(LinkPreview preview) {
        try {
            repository.save(LinkPreviewJpaEntity.from(preview));
        } catch (DataIntegrityViolationException e) {
            // 같은 URL 을 동시에 가져온 다른 요청이 먼저 저장했다. 캐시이므로 무시한다.
        }
    }
}
