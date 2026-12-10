/**
 * 구 앱 호환: 업데이트할 수 없는 레거시 Android 앱이 부르는 옛 API(/auth, /toast, /category, /user, /main/search, /api/v2/popup …)를
 * 옛 응답 모양({code, message, data})과 옛 헤더(accessToken, refreshToken)로 받아 v2 유스케이스에 연결한다.
 * Android 지원을 끝낼 때 이 모듈과 legacy_* 테이블만 지우면 된다.
 */
@ApplicationModule(allowedDependencies = {
        "common",
        "identity", "identity :: usecases", "identity :: model",
        "link :: usecases", "link :: model",
        "collection :: usecases", "collection :: model"
})
package com.app.toaster.legacy;

import org.springframework.modulith.ApplicationModule;
