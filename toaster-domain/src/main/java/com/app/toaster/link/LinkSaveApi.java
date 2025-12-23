package com.app.toaster.link;

/**
 * 다른 모듈(reward: "공용 토스트를 내 링크에 저장" 보상)이 사용자의 링크를 저장할 때 쓴다.
 */
public interface LinkSaveApi {

    /**
     * 이미 저장한 URL 이면 새로 만들지 않고 기존 링크 id 를 돌려준다.
     *
     * @param title null 이면 미리보기(OG) 제목을 쓴다
     */
    long save(long ownerId, String url, String title);
}
