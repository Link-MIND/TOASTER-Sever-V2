package com.app.toaster.link.domain;

/**
 * 다른 모듈이 URL 미리보기를 요청함. 커밋 이후 비동기로 처리한다.
 */
public record PreviewRequested(String url) {
}
