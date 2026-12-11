package com.app.toaster.share.application.port.out;

import java.util.Collection;
import java.util.List;

/** 사용자의 개인 링크 (link 모듈). 공용 컬렉션에 넣을 때 읽는다 */
public interface OwnedLinkPort {

    /** linkIds 중 userId 의 지워지지 않은 링크만. 남의 링크·없는 id 는 빠진다 */
    List<OwnedLink> findOwnedActive(long userId, Collection<Long> linkIds);

    /** @param title 사용자가 정한 제목, 없으면 null (미리보기 제목을 쓴다) */
    record OwnedLink(long id, String url, String title) {
    }
}
