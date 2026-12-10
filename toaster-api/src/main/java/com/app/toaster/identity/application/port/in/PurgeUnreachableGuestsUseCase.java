package com.app.toaster.identity.application.port.in;

/**
 * 다시 들어올 수 없게 된 게스트(소셜 계정 없음 + 세션 없음)를 탈퇴 처리한다. 매일 새벽 만료 세션을 지운 뒤에 돈다.
 */
public interface PurgeUnreachableGuestsUseCase {

    /**
     * @return 지운 게스트 수
     */
    int purgeUnreachableGuests();
}
