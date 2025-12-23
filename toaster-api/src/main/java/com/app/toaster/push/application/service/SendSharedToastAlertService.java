package com.app.toaster.push.application.service;

import com.app.toaster.push.application.port.in.SendSharedToastAlertUseCase;
import com.app.toaster.push.application.port.out.PushSenderPort;
import com.app.toaster.push.application.port.out.PushSenderPort.PushMessage;
import com.app.toaster.push.application.port.out.PushSenderPort.Result;
import com.app.toaster.push.application.port.out.PushTargetPort;
import com.app.toaster.push.application.port.out.PushTargetPort.Target;
import com.app.toaster.share.SharedToastAlert;
import com.app.toaster.share.SharedToastAlert.Recipient;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
class SendSharedToastAlertService implements SendSharedToastAlertUseCase {

    private static final Logger log = LoggerFactory.getLogger(SendSharedToastAlertService.class);

    /**
     * 공용 컬렉션을 볼 수 있는 앱만. 구 Android 앱(업데이트 불가)에는 공용 컬렉션 화면이 없어 알림을 눌러도 갈 곳이 없다.
     */
    private static final Set<String> PLATFORMS = Set.of("IOS", "MACOS");

    private final PushTargetPort pushTargetPort;
    private final PushSenderPort pushSenderPort;

    SendSharedToastAlertService(PushTargetPort pushTargetPort, PushSenderPort pushSenderPort) {
        this.pushTargetPort = pushTargetPort;
        this.pushSenderPort = pushSenderPort;
    }

    @Override
    public void send(SharedToastAlert alert) {
        Map<Long, Recipient> recipients = alert.recipients().stream()
                .collect(Collectors.toMap(Recipient::userId, Function.identity()));
        List<Target> targets = pushTargetPort.findTargets(recipients.keySet()).stream()
                .filter(target -> PLATFORMS.contains(target.platform()) && recipients.containsKey(target.userId()))
                .toList();
        Map<String, String> data = Map.of(
                "type", "SHARED_TOAST_" + alert.kind().name(),
                "collectionId", String.valueOf(alert.collectionId()));
        for (Target target : targets) {
            PushMessage message = new PushMessage(target.pushToken(),
                    SharedToastAlertMessages.title(alert.collectionTitle()),
                    SharedToastAlertMessages.body(alert.kind(), recipients.get(target.userId())),
                    "shared-" + alert.collectionId(),
                    data);
            Result result = pushSenderPort.send(message);
            if (result == Result.INVALID_TOKEN) {
                pushTargetPort.forget(target.pushToken());
            } else if (result == Result.FAILED) {
                log.warn("푸시 실패: user={}, collection={}, kind={}", target.userId(), alert.collectionId(), alert.kind());
            }
        }
    }
}
