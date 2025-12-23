package com.app.toaster.collection;

/**
 * 컬렉션 삭제 이벤트. 삭제 트랜잭션 안에서 동기로 전달된다 (link 모듈이 소속을 정리).
 */
public record CollectionDeleted(long ownerId, long collectionId) {
}
