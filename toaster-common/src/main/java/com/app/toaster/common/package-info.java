/**
 * 모든 모듈이 공유하는 커널: 에러 모델, 인증 사용자 해석, 보안/시간 설정.
 * 도메인 개념은 두지 않는다.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.app.toaster.common;

import org.springframework.modulith.ApplicationModule;
