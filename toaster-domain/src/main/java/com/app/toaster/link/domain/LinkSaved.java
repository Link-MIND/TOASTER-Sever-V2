package com.app.toaster.link.domain;

/**
 * 링크가 새로 저장됨. 커밋 이후 비동기로 미리보기를 가져오는 데 쓴다.
 */
public record LinkSaved(long linkId, String url) {
}
