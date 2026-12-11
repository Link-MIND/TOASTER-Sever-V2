package com.app.toaster.link.application.port.out;

import com.app.toaster.common.sync.SyncCursor;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import com.app.toaster.link.application.port.in.GetLinksUseCase.CollectionFilter;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase.SavedAndRead;
import com.app.toaster.link.domain.Link;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LinkPort {

    /**
     * 삭제되지 않았고 ownerId 소유인 링크만 찾는다. 남의 링크는 "없음" 으로 취급한다.
     */
    Optional<Link> findActive(long ownerId, long linkId);

    Optional<Link> findActiveByUrlHash(long ownerId, String urlHash);

    /** ids 중 ownerId 의 지워지지 않은 링크 (컬렉션 소속 포함) */
    List<Link> findActiveByIds(long ownerId, Collection<Long> ids);

    List<Link> findActivePage(long ownerId, Long cursor, int size, Boolean read, CollectionFilter collection);

    /**
     * since 이후 바뀐 링크를 (updatedAt, id) 오름차순으로. 삭제된 링크(톰스톤)도 포함한다.
     */
    List<Link> findChangedSince(long ownerId, SyncCursor since, int size);

    LinkCounts countActive(long ownerId);

    /**
     * 화면에 보이는 제목(직접 지은 제목, 없으면 미리보기 제목) 또는 URL 에 keyword 가 들어간 링크. 대소문자 무시, id 역순.
     */
    List<Link> search(long ownerId, String keyword, Long cursor, int size);

    /**
     * from 이후에 저장한 수와 읽은 수. 지금 살아있는 링크만 센다.
     */
    SavedAndRead countSince(long ownerId, Instant from);

    /**
     * 링크와 소속을 함께 저장한다.
     */
    Link save(Link link);

    /**
     * 컬렉션이 삭제됐을 때. 컬렉션이 클 수 있어 애그리거트를 하나씩 읽지 않고 일괄로 처리하며,
     * 영향받은 링크의 updatedAt 을 now 로 올려 동기화 피드에 실리게 한다.
     */
    void removeCollection(long ownerId, long collectionId, Instant now);

    void deleteAllByOwnerId(long ownerId);
}
