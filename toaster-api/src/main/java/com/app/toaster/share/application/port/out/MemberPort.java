package com.app.toaster.share.application.port.out;

import com.app.toaster.share.domain.Member;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface MemberPort {

    Optional<Member> find(long collectionId, long userId);

    List<Member> findAllByCollection(long collectionId);

    List<Member> findAllByUser(long userId);

    int count(long collectionId);

    Map<Long, Integer> countByCollections(Set<Long> collectionIds);

    Member save(Member member);

    void delete(long collectionId, long userId);

    void deleteAllByCollection(long collectionId);
}
