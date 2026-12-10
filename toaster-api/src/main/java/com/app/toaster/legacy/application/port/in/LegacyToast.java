package com.app.toaster.legacy.application.port.in;

/**
 * 구 앱의 링크(토스트) 한 줄. 클립 상세·최근 저장·검색이 같은 모양을 쓴다.
 * 구 Android 앱은 모르는 필드나 non-null 필드의 null 을 받으면 화면 전체가 실패하므로 필드 이름·순서를 바꾸지 않는다.
 *
 * @param categoryTitle 담긴 컬렉션 중 사용자 순서상 첫 번째 (v2 는 여러 컬렉션에 담길 수 있다). 없으면 null
 * @param thumbnailUrl  미리보기 이미지. 없으면 기본 썸네일(설정), 그것도 없으면 null
 */
public record LegacyToast(
        long toastId,
        String toastTitle,
        String linkUrl,
        boolean isRead,
        String categoryTitle,
        String thumbnailUrl
) {
}
