package com.app.toaster.link;

import java.util.Collection;
import java.util.List;

/**
 * 다른 모듈(share: "내 링크를 공용 컬렉션에 넣기")이 사용자의 링크를 읽을 때 쓴다.
 */
public interface LinkQueryApi {

    /**
     * linkIds 중 ownerId 의 지워지지 않은 링크만 돌려준다 (남의 링크·없는 id 는 빠진다). 순서는 정하지 않는다.
     */
    List<OwnedLink> findOwnedActive(long ownerId, Collection<Long> linkIds);

    /**
     * @param title 사용자가 직접 지정한 제목. null 이면 미리보기(OG) 제목을 쓰는 링크
     */
    record OwnedLink(long id, String url, String title) {
    }
}
