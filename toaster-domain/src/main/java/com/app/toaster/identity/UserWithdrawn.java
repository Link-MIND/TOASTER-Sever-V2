package com.app.toaster.identity;

/**
 * 회원 탈퇴 이벤트. identity 모듈이 외부에 공개하는 API 이다.
 * 구독자는 같은 트랜잭션 안에서 자기 컨텍스트의 사용자 데이터를 지운다.
 */
public record UserWithdrawn(long userId) {
}
