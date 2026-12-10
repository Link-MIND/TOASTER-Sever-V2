package com.app.toaster.legacy.adapter.in.web;

/**
 * 레거시 서버의 ApiResponse 와 같은 모양 {code, message, data}. 구 앱은 HTTP 2xx 일 때만 이 본문을 읽는다.
 * data 가 없으면 null 로 내려간다 (구 앱 쪽 data 는 nullable).
 * 메시지는 레거시 Success enum 의 문구를 그대로 쓴다.
 */
record LegacyResponse<T>(int code, String message, T data) {

    static <T> LegacyResponse<T> ok(String message, T data) {
        return new LegacyResponse<>(200, message, data);
    }

    static LegacyResponse<Void> ok(String message) {
        return new LegacyResponse<>(200, message, null);
    }

    static LegacyResponse<Void> created(String message) {
        return new LegacyResponse<>(201, message, null);
    }

    /** 없앤 기능. 구 앱은 2xx 가 아니면 본문을 읽지 않고 실패로 처리한다 */
    static LegacyResponse<Void> gone(String message) {
        return new LegacyResponse<>(410, message, null);
    }
}
