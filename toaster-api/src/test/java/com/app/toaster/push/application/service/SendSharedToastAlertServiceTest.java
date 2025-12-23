package com.app.toaster.push.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.app.toaster.push.application.port.out.PushSenderPort;
import com.app.toaster.push.application.port.out.PushSenderPort.PushMessage;
import com.app.toaster.push.application.port.out.PushSenderPort.Result;
import com.app.toaster.push.application.port.out.PushTargetPort;
import com.app.toaster.share.SharedToastAlert;
import com.app.toaster.share.SharedToastAlert.Kind;
import com.app.toaster.share.SharedToastAlert.Recipient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SendSharedToastAlertServiceTest {

    private final List<String> forgotten = new ArrayList<>();
    private final List<PushMessage> sent = new ArrayList<>();

    private final PushTargetPort targets = new PushTargetPort() {
        @Override
        public List<Target> findTargets(Set<Long> userIds) {
            return List.of(
                    new Target(1L, "ios-1", "IOS"),
                    new Target(1L, "mac-1", "MACOS"),
                    new Target(2L, "old-android-2", "ANDROID"),
                    new Target(2L, "ios-gone-2", "IOS"));
        }

        @Override
        public void forget(String pushToken) {
            forgotten.add(pushToken);
        }
    };

    private final PushSenderPort sender = message -> {
        sent.add(message);
        return message.token().contains("gone") ? Result.INVALID_TOKEN : Result.SENT;
    };

    private final SendSharedToastAlertService service = new SendSharedToastAlertService(targets, sender);

    @Test
    void sendsPerRecipientCountToAppsThatShowSharedCollections() {
        service.send(new SharedToastAlert(Kind.ABOUT_TO_BURN, 7L, "맛집",
                List.of(new Recipient(1L, 3, "성수동 소금빵"), new Recipient(2L, 1, "을지로 노포 국밥"))));

        // 구 Android 앱에는 공용 컬렉션 화면이 없어 보내지 않는다
        assertThat(sent).extracting(PushMessage::token).containsExactly("ios-1", "mac-1", "ios-gone-2");
        assertThat(sent.getFirst().title()).isEqualTo("🔥 맛집");
        assertThat(sent.getFirst().body()).isEqualTo("'성수동 소금빵' 외 2개가 24시간 안에 타요. 읽으면 지킬 수 있어요.");
        assertThat(sent.getLast().body()).isEqualTo("'을지로 노포 국밥' 토스트가 24시간 안에 타요. 읽으면 지킬 수 있어요.");
        assertThat(sent.getFirst().threadId()).isEqualTo("shared-7");
        assertThat(sent.getFirst().data()).isEqualTo(Map.of("type", "SHARED_TOAST_ABOUT_TO_BURN", "collectionId", "7"));
        // 등록이 풀린 토큰은 지운다
        assertThat(forgotten).containsExactly("ios-gone-2");
    }

    @Test
    void burntMessageDoesNotAskUploaderToRead() {
        service.send(new SharedToastAlert(Kind.BURNT, 7L, "맛집",
                List.of(new Recipient(1L, 1, "아주아주아주아주아주아주아주아주 긴 토스트 제목이에요 서른 자를 넘겨요"))));

        assertThat(sent.getFirst().body())
                .isEqualTo("'아주아주아주아주아주아주아주아주 긴 토스트 제목이에요 서…' 토스트가 탔어요. 탄 토스트 보관함에서 되살릴 수 있어요.");
    }
}
