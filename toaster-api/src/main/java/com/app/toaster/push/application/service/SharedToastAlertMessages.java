package com.app.toaster.push.application.service;

import com.app.toaster.share.SharedToastAlert.Kind;
import com.app.toaster.share.SharedToastAlert.Recipient;

/**
 * 탈 토스트 알림 문구. 받는 사람마다 해당하는 토스트 수가 다르다.
 */
final class SharedToastAlertMessages {

    private static final int SAMPLE_TITLE_MAX = 30;

    private SharedToastAlertMessages() {
    }

    static String title(String collectionTitle) {
        return "🔥 " + collectionTitle;
    }

    /**
     * 곧 탈 토스트는 받는 사람(올린 사람이 아닌 멤버)이 읽으면 지켜진다.
     * 탄 토스트는 받는 사람 중 올린 사람도 있으므로 "읽으면" 이 아니라 보관함에서 되살릴 수 있다고만 한다
     * (다른 멤버가 읽거나 올린 사람이 다시 올리면 되살아난다).
     */
    static String body(Kind kind, Recipient recipient) {
        String subject = recipient.toastCount() == 1
                ? "'" + shorten(recipient.sampleTitle()) + "' 토스트가"
                : "'" + shorten(recipient.sampleTitle()) + "' 외 " + (recipient.toastCount() - 1) + "개가";
        return switch (kind) {
            case ABOUT_TO_BURN -> subject + " 24시간 안에 타요. 읽으면 지킬 수 있어요.";
            case BURNT -> subject + " 탔어요. 탄 토스트 보관함에서 되살릴 수 있어요.";
        };
    }

    private static String shorten(String title) {
        String stripped = title == null ? "" : title.strip();
        return stripped.length() <= SAMPLE_TITLE_MAX ? stripped : stripped.substring(0, SAMPLE_TITLE_MAX) + "…";
    }
}
