package com.app.toaster.reward.application.port.in;

import com.app.toaster.reward.domain.RewardAction;

public interface CompleteRewardUseCase {

    /**
     * "완료하기". AdMob 의 시청 확인이 아직 안 왔으면 REWARD_NOT_VERIFIED(409) — 앱은 잠시 뒤 다시 누르게 한다.
     * 이미 완료한 티켓이면 다시 적용하지 않고 성공으로 답한다.
     */
    Completed complete(long userId, String token);

    /**
     * @param applied         이번에 실제로 바뀐 것이 있는지 (예: 광고를 보는 사이 누가 읽어 이미 지켜졌으면 false)
     * @param linkId          SAVE_TOAST_TO_MY_LINKS 일 때 저장된 내 링크
     * @param collectionLimit ADD_COLLECTION_SLOTS 일 때 새 한도
     */
    record Completed(RewardAction action, boolean applied, Long linkId, Integer collectionLimit) {
    }
}
