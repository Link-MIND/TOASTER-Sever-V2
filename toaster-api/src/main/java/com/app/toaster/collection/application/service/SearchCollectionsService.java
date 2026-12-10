package com.app.toaster.collection.application.service;

import com.app.toaster.collection.application.port.in.SearchCollectionsUseCase;
import com.app.toaster.collection.application.port.out.CollectionPort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 컬렉션은 사용자당 최대 {@link Collection#MAX_PER_USER} 개라서 DB 에서 LIKE 로 거르지 않고
 * 이미 인덱스를 타는 목록 조회 결과를 메모리에서 거른다.
 */
@Service
class SearchCollectionsService implements SearchCollectionsUseCase {

    private static final int MAX_KEYWORD_LENGTH = 30;

    private final CollectionPort collectionPort;

    SearchCollectionsService(CollectionPort collectionPort) {
        this.collectionPort = collectionPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Collection> search(long ownerId, String keyword) {
        String needle = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
        if (needle.isEmpty() || needle.length() > MAX_KEYWORD_LENGTH) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        return collectionPort.findAllActive(ownerId).stream()
                .filter(c -> c.title().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(Collection.BY_SORT_ORDER)
                .toList();
    }
}
