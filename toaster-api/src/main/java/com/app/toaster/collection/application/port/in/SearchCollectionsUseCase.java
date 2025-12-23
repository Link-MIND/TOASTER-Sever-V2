package com.app.toaster.collection.application.port.in;

import com.app.toaster.collection.domain.Collection;
import java.util.List;

public interface SearchCollectionsUseCase {

    /**
     * 제목에 keyword 가 들어간 내 컬렉션 (대소문자 무시, 사용자가 정한 순서).
     *
     * @param keyword 앞뒤 공백을 뺀 1~30자
     */
    List<Collection> search(long ownerId, String keyword);
}
