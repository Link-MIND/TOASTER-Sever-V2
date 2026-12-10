package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.identity.PushTargetApi;
import com.app.toaster.identity.PushTargetApi.PushTarget;
import com.app.toaster.share.SharedToastAlert;
import com.app.toaster.share.SharedToastAlert.Kind;
import com.app.toaster.share.SharedToastAlert.Recipient;
import com.app.toaster.share.application.port.in.SendToastAlertsUseCase;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

/**
 * 탈 토스트 알림: 24시간 남으면 올린 사람을 뺀 멤버에게, 타면 멤버 전원에게, 컬렉션별로 묶어서, 밤에는 미룬다.
 */
@RecordApplicationEvents
class ToastAlertIntegrationTest extends IntegrationTestSupport {

    private static final String BASE = "/api/v1/shared-collections";
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    @Autowired
    SendToastAlertsUseCase sendToastAlertsUseCase;

    @Autowired
    ApplicationEvents events;

    @Autowired
    PushTargetApi pushTargetApi;

    @Test
    void aboutToBurnThenBurntGroupedByCollection() throws Exception {
        moveClockToNextKst(10);   // 공유 시계는 앞으로만 간다: 다음 날 오전 10시에서 시작
        String owner = access(signIn("alert-owner", "ios", "IOS"));
        String member = access(signIn("alert-member", "ios", "IOS"));
        int collection = JsonPath.read(expect(post(BASE), owner, "{\"title\":\"맛집\"}", 201), "$.id");
        join(owner, member, collection);
        addItem(owner, collection, "https://a.example.com/1");
        addItem(owner, collection, "https://a.example.com/2");
        addItem(member, collection, "https://a.example.com/3");

        // 6일 1시간 뒤(오전 11시): 세 토스트 모두 24시간 안에 탄다
        clock.advance(Duration.ofDays(6).plusHours(1));
        sendToastAlertsUseCase.sendDueAlerts();
        SharedToastAlert soon = alertFor(collection, Kind.ABOUT_TO_BURN);
        assertThat(soon.collectionTitle()).isEqualTo("맛집");
        // 자기가 올린 토스트는 빼고 센다
        assertThat(soon.recipients()).extracting(Recipient::userId, Recipient::toastCount)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(userId(owner), 1),
                        org.assertj.core.groups.Tuple.tuple(userId(member), 2));

        // 같은 알림은 다시 보내지 않는다
        events.clear();
        sendToastAlertsUseCase.sendDueAlerts();
        assertThat(alertsFor(collection)).isEmpty();

        // 하루 뒤(정오): 탔다 → 멤버 전원, 토스트 3개
        clock.advance(Duration.ofDays(1));
        sendToastAlertsUseCase.sendDueAlerts();
        SharedToastAlert burnt = alertFor(collection, Kind.BURNT);
        assertThat(burnt.recipients()).extracting(Recipient::toastCount).containsOnly(3);
        assertThat(burnt.recipients()).hasSize(2);
    }

    @Test
    void readToastIsNotAlertedAndNightAlertsWaitForMorning() throws Exception {
        moveClockToNextKst(10);
        String owner = access(signIn("alert-owner-2", "ios", "IOS"));
        String member = access(signIn("alert-member-2", "ios", "IOS"));
        int collection = JsonPath.read(expect(post(BASE), owner, "{\"title\":\"읽을거리\"}", 201), "$.id");
        join(owner, member, collection);
        int read = addItem(owner, collection, "https://b.example.com/read");
        addItem(owner, collection, "https://b.example.com/unread");
        noContent(post(BASE + "/" + collection + "/items/" + read + "/read"), member, null);   // 멤버가 읽어서 지켜짐

        // 6일 12시간 뒤 = 밤 22시: 아무것도 보내지 않는다
        clock.advance(Duration.ofDays(6).plusHours(12));
        sendToastAlertsUseCase.sendDueAlerts();
        assertThat(alertsFor(collection)).isEmpty();

        // 다음 날 아침 8시: 밤사이 미뤄진 알림이 나간다 (아직 2시간 남음). 읽힌 토스트는 빠진다
        clock.advance(Duration.ofHours(10));
        sendToastAlertsUseCase.sendDueAlerts();
        SharedToastAlert soon = alertFor(collection, Kind.ABOUT_TO_BURN);
        assertThat(soon.recipients()).extracting(Recipient::userId).containsExactly(userId(member));
        assertThat(soon.recipients().getFirst().toastCount()).isEqualTo(1);
        assertThat(soon.recipients().getFirst().sampleTitle()).isEqualTo("b.example.com");
    }

    @Test
    void deviceCanUpdatePushTokenAndTurnAlertsOff() throws Exception {
        String token = access(signIn("push-1", "ios", "IOS"));
        long me = userId(token);

        noContent(patch("/api/v1/devices/me/push"), token, "{\"pushToken\":\"fcm-token-1\",\"enabled\":true}");
        assertThat(pushTargetApi.findPushTargets(Set.of(me))).extracting(PushTarget::pushToken).containsExactly("fcm-token-1");

        noContent(patch("/api/v1/devices/me/push"), token, "{\"enabled\":false}");
        assertThat(pushTargetApi.findPushTargets(Set.of(me))).isEmpty();

        noContent(patch("/api/v1/devices/me/push"), token, "{\"enabled\":true}");   // 토큰은 그대로
        assertThat(pushTargetApi.findPushTargets(Set.of(me))).extracting(PushTarget::platform).containsExactly("IOS");

        pushTargetApi.forgetPushToken("fcm-token-1");   // FCM 이 등록 해제됐다고 답한 경우
        assertThat(pushTargetApi.findPushTargets(Set.of(me))).isEmpty();
    }

    // ---------- helpers ----------

    private void moveClockToNextKst(int hour) {
        ZonedDateTime now = clock.instant().atZone(KST);
        ZonedDateTime target = now.toLocalDate().plusDays(1).atTime(hour, 0).atZone(KST);
        clock.advance(Duration.between(now, target));
    }

    private void join(String owner, String member, int collection) throws Exception {
        String url = JsonPath.read(expect(post(BASE + "/" + collection + "/invites"), owner, "{\"role\":\"EDITOR\"}", 201), "$.url");
        perform(post("/api/v1/invites/" + url.substring(url.lastIndexOf('/') + 1) + "/accept"), member, null);
    }

    private int addItem(String token, int collection, String url) throws Exception {
        return JsonPath.read(perform(post(BASE + "/" + collection + "/items"), token, "{\"url\":\"" + url + "\"}"), "$.id");
    }

    private long userId(String token) throws Exception {
        return JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");
    }

    /** 다른 테스트의 컬렉션도 같은 DB 에 있으므로 이 컬렉션 것만 본다 */
    private List<SharedToastAlert> alertsFor(int collection) {
        return events.stream(SharedToastAlert.class).filter(a -> a.collectionId() == collection).toList();
    }

    private SharedToastAlert alertFor(int collection, Kind kind) {
        List<SharedToastAlert> found = alertsFor(collection).stream().filter(a -> a.kind() == kind).toList();
        assertThat(found).hasSize(1);
        return found.getFirst();
    }
}
