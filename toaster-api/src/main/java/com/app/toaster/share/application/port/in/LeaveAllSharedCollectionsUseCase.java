package com.app.toaster.share.application.port.in;

/**
 * 회원 탈퇴 시: 모든 공용 컬렉션에서 나가고(방장이면 위임), 올린 링크의 작성자 표시를 지운다.
 */
public interface LeaveAllSharedCollectionsUseCase {

    void leaveAll(long userId);
}
