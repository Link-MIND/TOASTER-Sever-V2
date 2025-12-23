package com.app.toaster;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.app.toaster.reward.application.port.out.AdMobKeyPort;
import com.app.toaster.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * 리워드 광고: 티켓 → (광고 시청) → AdMob SSV 콜백 → "완료하기". AdMob 서버 역할은 테스트 키로 서명해 흉내 낸다.
 */
class RewardFlowIntegrationTest extends IntegrationTestSupport {

    private static final String SHARED = "/api/v1/shared-collections";
    private static final KeyPair ADMOB = keyPair();
    private static final AtomicInteger TX = new AtomicInteger();

    @MockitoBean
    AdMobKeyPort adMobKeyPort;

    @BeforeEach
    void admobKeys() {
        given(adMobKeyPort.find(anyLong())).willReturn(Optional.of(ADMOB.getPublic()));
        moveClockToNextKst(10);   // 하루 한도가 날짜를 넘어가지 않게 오전에서 시작
    }

    @Test
    void reviveBurntToastOnlyAfterAdMobConfirms() throws Exception {
        String owner = access(signIn("reward-owner-1", "ios", "IOS"));
        String member = access(signIn("reward-member-1", "ios", "IOS"));
        int collection = sharedCollection(owner, member);
        int item = addItem(owner, collection, "https://reward.example.com/burnt");
        clock.advance(Duration.ofDays(7).plusHours(1));   // 아무도 안 읽어서 탔다
        assertThat(itemIds(member, collection, true)).containsExactly(item);

        String token = ticket(member, "REVIVE_BURNT_TOAST", collection, item);
        // AdMob 확인 전에는 완료할 수 없다
        assertThat(code(expect(post("/api/v1/rewards/" + token + "/complete"), member, null, 409))).isEqualTo("REWARD_NOT_VERIFIED");
        // 서명이 틀린 콜백은 거절
        expect(get("/api/v1/rewards/admob/ssv?custom_data=" + token + "&transaction_id=x&user_id=1&signature=AAAA&key_id=1"),
                null, null, 403);

        ssv(token, userId(member));
        String done = perform(post("/api/v1/rewards/" + token + "/complete"), member, null);
        assertThat(JsonPath.<Boolean>read(done, "$.applied")).isTrue();
        assertThat(itemIds(member, collection, false)).containsExactly(item);   // 되살아남

        // 두 번 눌러도 한 번만
        assertThat(JsonPath.<Boolean>read(perform(post("/api/v1/rewards/" + token + "/complete"), member, null), "$.applied"))
                .isFalse();
        // 안 탄 토스트는 "되살리기" 대상이 아니다 (광고를 보기 전에 거절)
        assertThat(code(expect(post("/api/v1/rewards"), member,
                "{\"action\":\"REVIVE_BURNT_TOAST\",\"collectionId\":" + collection + ",\"itemId\":" + item + "}", 409)))
                .isEqualTo("REWARD_NOT_APPLICABLE");
    }

    @Test
    void extendToastAndSaveToMyLinks() throws Exception {
        String owner = access(signIn("reward-owner-2", "ios", "IOS"));
        String member = access(signIn("reward-member-2", "ios", "IOS"));
        int collection = sharedCollection(owner, member);
        int item = addItem(owner, collection, "https://reward.example.com/soon");
        clock.advance(Duration.ofDays(6).plusHours(2));   // 22시간 남음

        String extend = ticket(member, "EXTEND_TOAST", collection, item);
        ssv(extend, userId(member));
        perform(post("/api/v1/rewards/" + extend + "/complete"), member, null);
        Instant burnsAt = jdbc.sql("SELECT burns_at FROM shared_items WHERE id = ?").param(item)
                .query(OffsetDateTime.class).single().toInstant();
        assertThat(burnsAt).isAfter(clock.instant().plus(Duration.ofDays(6)));   // 지금부터 7일 다시

        String save = ticket(member, "SAVE_TOAST_TO_MY_LINKS", collection, item);
        ssv(save, userId(member));
        String saved = perform(post("/api/v1/rewards/" + save + "/complete"), member, null);
        int linkId = JsonPath.read(saved, "$.linkId");
        assertThat(JsonPath.<String>read(perform(get("/api/v1/links/" + linkId), member, null), "$.url"))
                .isEqualTo("https://reward.example.com/soon");

        // 멤버가 아니면 토스트 보상을 만들 수 없다
        String stranger = access(signIn("reward-stranger-2", "ios", "IOS"));
        expect(post("/api/v1/rewards"), stranger,
                "{\"action\":\"SAVE_TOAST_TO_MY_LINKS\",\"collectionId\":" + collection + ",\"itemId\":" + item + "}", 404);
    }

    @Test
    void collectionLimitGrowsByFivePerAdAndDailyLimitIsTen() throws Exception {
        String token = access(signIn("reward-slots-1", "ios", "IOS"));
        for (int i = 1; i <= 10; i++) {
            expect(post("/api/v1/collections"), token, "{\"title\":\"클립" + i + "\"}", 201);
        }
        assertThat(code(expect(post("/api/v1/collections"), token, "{\"title\":\"클립11\"}", 400)))
                .isEqualTo("COLLECTION_LIMIT_EXCEEDED");
        assertThat(JsonPath.<Integer>read(perform(get("/api/v1/collections/quota"), token, null), "$.limit")).isEqualTo(10);

        long me = userId(token);
        for (int i = 0; i < 10; i++) {
            String ticket = ticket(token, "ADD_COLLECTION_SLOTS", null, null);
            ssv(ticket, me);
            perform(post("/api/v1/rewards/" + ticket + "/complete"), token, null);
        }
        assertThat(JsonPath.<Integer>read(perform(get("/api/v1/collections/quota"), token, null), "$.limit")).isEqualTo(60);
        expect(post("/api/v1/collections"), token, "{\"title\":\"클립11\"}", 201);

        // 오늘 10번 받았으니 11번째 광고는 보기 전에 거절, 다음 날은 다시 된다
        assertThat(code(expect(post("/api/v1/rewards"), token, "{\"action\":\"ADD_COLLECTION_SLOTS\"}", 429)))
                .isEqualTo("REWARD_DAILY_LIMIT");
        clock.advance(Duration.ofDays(1));
        ticket(token, "ADD_COLLECTION_SLOTS", null, null);
    }

    @Test
    void callbackForAnotherUserDoesNotCountAndOnlyOwnerCanComplete() throws Exception {
        String token = access(signIn("reward-guard-1", "ios", "IOS"));
        String other = access(signIn("reward-guard-2", "ios", "IOS"));
        String ticket = ticket(token, "ADD_COLLECTION_SLOTS", null, null);

        ssv(ticket, userId(other));   // 서명은 맞지만 다른 사용자 → 무시
        assertThat(code(expect(post("/api/v1/rewards/" + ticket + "/complete"), token, null, 409))).isEqualTo("REWARD_NOT_VERIFIED");

        ssv(ticket, userId(token));
        expect(post("/api/v1/rewards/" + ticket + "/complete"), other, null, 404);
        perform(post("/api/v1/rewards/" + ticket + "/complete"), token, null);
    }

    // ---------- helpers ----------

    private String ticket(String token, String action, Integer collection, Integer item) throws Exception {
        String body = collection == null ? "{\"action\":\"" + action + "\"}"
                : "{\"action\":\"" + action + "\",\"collectionId\":" + collection + ",\"itemId\":" + item + "}";
        return JsonPath.read(expect(post("/api/v1/rewards"), token, body, 201), "$.token");
    }

    /** AdMob 서버가 보내는 SSV 콜백 (signature, key_id 가 마지막 두 파라미터) */
    private void ssv(String ticketToken, long userId) throws Exception {
        String content = "ad_network=5450213213286189855&ad_unit=1234567890&custom_data=" + ticketToken
                + "&reward_amount=1&reward_item=reward&timestamp=" + clock.millis()
                + "&transaction_id=tx-" + TX.incrementAndGet() + "&user_id=" + userId;
        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign(ADMOB.getPrivate());
        signer.update(content.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signer.sign());
        expect(get("/api/v1/rewards/admob/ssv?" + content + "&signature=" + signature + "&key_id=1268887"), null, null, 200);
    }

    private int sharedCollection(String owner, String member) throws Exception {
        int collection = JsonPath.read(expect(post(SHARED), owner, "{\"title\":\"보상\"}", 201), "$.id");
        String url = JsonPath.read(expect(post(SHARED + "/" + collection + "/invites"), owner, "{\"role\":\"EDITOR\"}", 201), "$.url");
        perform(post("/api/v1/invites/" + url.substring(url.lastIndexOf('/') + 1) + "/accept"), member, null);
        return collection;
    }

    private int addItem(String token, int collection, String url) throws Exception {
        return JsonPath.read(perform(post(SHARED + "/" + collection + "/items"), token, "{\"url\":\"" + url + "\"}"), "$.id");
    }

    private List<Integer> itemIds(String token, int collection, boolean burnt) throws Exception {
        return JsonPath.read(perform(get(SHARED + "/" + collection + "/items?burnt=" + burnt), token, null), "$.items[*].id");
    }

    private long userId(String token) throws Exception {
        return JsonPath.<Integer>read(perform(get("/api/v1/users/me"), token, null), "$.userId");
    }

    private static String code(String problem) {
        return JsonPath.read(problem, "$.code");
    }

    private void moveClockToNextKst(int hour) {
        ZoneId kst = ZoneId.of("Asia/Seoul");
        ZonedDateTime now = clock.instant().atZone(kst);
        clock.advance(Duration.between(now, now.toLocalDate().plusDays(1).atTime(hour, 0).atZone(kst)));
    }

    private static KeyPair keyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
