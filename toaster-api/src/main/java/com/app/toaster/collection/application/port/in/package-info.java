/**
 * collection 의 유스케이스. 구 앱 호환(legacy) 모듈만 쓰도록 열어 둔 named interface 다.
 * 다른 모듈은 base 패키지의 공개 API 만 쓴다 (ModularityTest 가 검사).
 */
@NamedInterface("usecases")
package com.app.toaster.collection.application.port.in;

import org.springframework.modulith.NamedInterface;
