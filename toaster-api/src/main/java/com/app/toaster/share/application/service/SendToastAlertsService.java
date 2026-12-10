package com.app.toaster.share.application.service;

import com.app.toaster.common.url.LinkUrl;
import com.app.toaster.share.SharedToastAlert;
import com.app.toaster.share.SharedToastAlert.Kind;
import com.app.toaster.share.SharedToastAlert.Recipient;
import com.app.toaster.share.application.port.in.SendToastAlertsUseCase;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.ToastAlertPort;
import com.app.toaster.share.application.port.out.ToastAlertPort.DueToast;
import com.app.toaster.share.domain.Member;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SendToastAlertsService implements SendToastAlertsUseCase {

    /** 이 시간 안에 탈 토스트를 "곧 탄다" 고 알린다 */
    static final Duration ABOUT_TO_BURN_WINDOW = Duration.ofHours(24);
    /**
     * 이보다 오래전에 탄 토스트는 알리지 않는다. 밤에 미룬 알림(최대 11시간)은 담으면서,
     * 서버가 오래 멈췄거나 처음 켰을 때 지난 일을 한꺼번에 보내지 않게.
     */
    static final Duration BURNT_LOOKBACK = Duration.ofHours(24);
    private static final ZoneId QUIET_ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalTime QUIET_FROM = LocalTime.of(21, 0);
    private static final LocalTime QUIET_UNTIL = LocalTime.of(8, 0);

    private final ToastAlertPort toastAlertPort;
    private final MemberPort memberPort;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    SendToastAlertsService(ToastAlertPort toastAlertPort, MemberPort memberPort, ApplicationEventPublisher events,
                           Clock clock) {
        this.toastAlertPort = toastAlertPort;
        this.memberPort = memberPort;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public int sendDueAlerts() {
        Instant now = Instant.now(clock);
        if (isQuietHours(now)) {
            return 0;
        }
        // 탄 것부터: 밤새 미뤄진 사이에 타 버린 토스트는 "곧 탄다" 대신 "탔다" 만 받는다
        int sent = send(Kind.BURNT, toastAlertPort.findDue(Kind.BURNT, now.minus(BURNT_LOOKBACK), now), now);
        sent += send(Kind.ABOUT_TO_BURN, toastAlertPort.findDue(Kind.ABOUT_TO_BURN, now, now.plus(ABOUT_TO_BURN_WINDOW)), now);
        return sent;
    }

    private int send(Kind kind, List<DueToast> due, Instant now) {
        if (due.isEmpty()) {
            return 0;
        }
        toastAlertPort.markSent(kind, due, now);
        int published = 0;
        Map<Long, List<DueToast>> byCollection = due.stream()
                .collect(Collectors.groupingBy(DueToast::collectionId, LinkedHashMap::new, Collectors.toList()));
        for (List<DueToast> toasts : byCollection.values()) {
            List<Recipient> recipients = recipients(kind, toasts);
            if (!recipients.isEmpty()) {
                DueToast first = toasts.getFirst();
                events.publishEvent(new SharedToastAlert(kind, first.collectionId(), first.collectionTitle(), recipients));
                published++;
            }
        }
        return published;
    }

    /**
     * 곧 탈 토스트: 올린 사람을 뺀 멤버 (아직 안 탔다 = 올린 사람 말고는 아무도 안 읽었다). 탄 토스트: 멤버 전원.
     */
    private List<Recipient> recipients(Kind kind, List<DueToast> toasts) {
        List<Member> members = memberPort.findAllByCollection(toasts.getFirst().collectionId());
        List<Recipient> recipients = new ArrayList<>();
        for (Member member : members) {
            List<DueToast> mine = kind == Kind.BURNT ? toasts
                    : toasts.stream().filter(t -> !Objects.equals(t.addedBy(), member.userId())).toList();
            if (!mine.isEmpty()) {
                recipients.add(new Recipient(member.userId(), mine.size(), displayTitle(mine.getFirst())));
            }
        }
        return recipients;
    }

    private static String displayTitle(DueToast toast) {
        return toast.title() != null ? toast.title() : new LinkUrl(toast.url()).host();
    }

    static boolean isQuietHours(Instant now) {
        LocalTime time = now.atZone(QUIET_ZONE).toLocalTime();
        return !time.isBefore(QUIET_FROM) || time.isBefore(QUIET_UNTIL);
    }
}
