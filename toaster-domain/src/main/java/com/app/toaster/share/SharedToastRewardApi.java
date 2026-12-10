package com.app.toaster.share;

/**
 * 리워드 광고(reward 모듈)가 공용 토스트에 보상을 적용할 때 쓴다. 모두 멤버만 할 수 있고, 멤버가 아니면 없는 것으로 친다(404).
 */
public interface SharedToastRewardApi {

    ToastState state(long userId, long collectionId, long itemId);

    /**
     * 지금부터 7일 다시 시작 (탄 토스트 되살리기, 곧 탈 토스트 연장 모두). 그 사이 누가 읽어 지켜졌으면 아무것도 하지 않는다.
     *
     * @return 실제로 타이머를 다시 시작했으면 true
     */
    boolean keepAlive(long userId, long collectionId, long itemId);

    /**
     * "내 링크에 저장" 할 토스트의 URL 과 제목.
     */
    ToastLink toastLink(long userId, long collectionId, long itemId);

    enum ToastState {
        /** 아무도 안 읽은 채 탔다 */
        BURNT,
        /** 아직 안 탔지만 아무도 안 읽었다 (타이머가 흐르는 중) */
        TOASTING,
        /** 누군가 읽어 영구히 지켜졌다 */
        SAVED
    }

    /**
     * @param title 올린 사람이 붙인 제목. 없으면 null (링크 저장 때 미리보기 제목을 쓴다)
     */
    record ToastLink(String url, String title) {
    }
}
