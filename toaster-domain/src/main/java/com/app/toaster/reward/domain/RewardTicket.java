package com.app.toaster.reward.domain;

import com.app.toaster.common.error.BusinessException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * 리워드 광고 한 번. 앱이 광고를 보여주기 전에 만들고(PENDING), AdMob 이 시청 완료를 서버로 알려 주면(SSV) EARNED,
 * 사용자가 "완료하기" 를 누르면 보상을 적용하고 COMPLETED.
 *
 * @param token         광고 요청의 custom_data 로 실어 보내는 추측 불가능한 값. 앱과 AdMob 은 이 값으로 티켓을 가리킨다
 * @param transactionId AdMob 이 보상마다 주는 id. 같은 보상이 두 번 들어와도 한 번만 인정한다
 */
public record RewardTicket(
        String token,
        long userId,
        RewardAction action,
        Long collectionId,
        Long itemId,
        Status status,
        String transactionId,
        Instant createdAt,
        Instant earnedAt,
        Instant completedAt
) {
    /** 하루(한국 날짜)에 받을 수 있는 보상 수 */
    public static final int DAILY_LIMIT = 10;
    /** 티켓을 만든 뒤 이 안에 광고를 끝까지 봐야 한다 */
    public static final Duration WATCH_WINDOW = Duration.ofHours(1);
    /** 광고를 본 뒤 이 안에 "완료하기" 를 누르면 된다 (앱을 꺼서 못 눌렀어도 나중에 받을 수 있게) */
    public static final Duration REDEEM_WINDOW = Duration.ofDays(7);

    public enum Status { PENDING, EARNED, COMPLETED }

    public RewardTicket {
        Objects.requireNonNull(token);
        Objects.requireNonNull(action);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        if (action.targetsToast() != (collectionId != null && itemId != null)) {
            throw new BusinessException(RewardErrorCode.INVALID_REWARD_TARGET);
        }
    }

    public static RewardTicket issue(String token, long userId, RewardAction action, Long collectionId, Long itemId,
                                     Instant now) {
        return action.targetsToast()
                ? new RewardTicket(token, userId, action, collectionId, itemId, Status.PENDING, null, now, null, null)
                : new RewardTicket(token, userId, action, null, null, Status.PENDING, null, now, null, null);
    }

    /**
     * AdMob 이 시청 완료를 알려 왔을 때. 이미 받은 티켓이면 그대로 (AdMob 은 같은 알림을 다시 보낼 수 있다).
     */
    public RewardTicket earn(String newTransactionId, Instant now) {
        if (status != Status.PENDING) {
            return this;
        }
        if (now.isAfter(createdAt.plus(WATCH_WINDOW))) {
            throw new BusinessException(RewardErrorCode.REWARD_EXPIRED);
        }
        return new RewardTicket(token, userId, action, collectionId, itemId, Status.EARNED, newTransactionId,
                createdAt, now, null);
    }

    public RewardTicket complete(Instant now) {
        return switch (status) {
            case PENDING -> throw new BusinessException(
                    now.isAfter(createdAt.plus(WATCH_WINDOW)) ? RewardErrorCode.REWARD_EXPIRED : RewardErrorCode.REWARD_NOT_VERIFIED);
            case COMPLETED -> this;
            case EARNED -> {
                if (now.isAfter(earnedAt.plus(REDEEM_WINDOW))) {
                    throw new BusinessException(RewardErrorCode.REWARD_EXPIRED);
                }
                yield new RewardTicket(token, userId, action, collectionId, itemId, Status.COMPLETED, transactionId,
                        createdAt, earnedAt, now);
            }
        };
    }

    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }
}
