package com.app.toaster.common.web;

/**
 * Access Token 에서 꺼낸 인증 주체. 기기(device) 단위로 세션이 나뉜다.
 */
public record AuthUser(long userId, long deviceId) {
}
