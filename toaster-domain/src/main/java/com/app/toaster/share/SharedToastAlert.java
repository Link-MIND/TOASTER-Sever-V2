package com.app.toaster.share;

import java.util.List;

/**
 * 공용 컬렉션 하나에서 곧 타거나 방금 탄 토스트를 알리라는 요청. 컬렉션·알림 종류별로 묶여 있다.
 * push 모듈이 받아 각 받는 사람의 기기로 보낸다.
 *
 * @param recipients 사람마다 해당하는 토스트 수가 다르다 (곧 탈 토스트는 자기가 올린 것을 빼고 센다)
 */
public record SharedToastAlert(Kind kind, long collectionId, String collectionTitle, List<Recipient> recipients) {

    public SharedToastAlert {
        recipients = List.copyOf(recipients);
    }

    public enum Kind {
        /** 24시간 안에 아무도 안 읽으면 탄다. 올린 사람을 뺀 멤버에게 */
        ABOUT_TO_BURN,
        /** 탔다. 멤버 전원에게 */
        BURNT
    }

    /**
     * @param sampleTitle 알림 문구에 쓸 토스트 하나의 제목 (가장 먼저 타는 것)
     */
    public record Recipient(long userId, int toastCount, String sampleTitle) {
    }
}
