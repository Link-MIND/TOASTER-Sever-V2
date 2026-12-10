/**
 * 푸시 알림 발송. 다른 모듈의 이벤트(예: share.SharedToastAlert)를 받아 받는 사람의 기기(identity.PushTargetApi)로 FCM 을 보낸다.
 * FCM 은 iOS·Android 모두에 쓴다 (iOS 앱도 Firebase Messaging 토큰을 쓴다).
 */
@ApplicationModule(allowedDependencies = {"common", "identity", "share"})
package com.app.toaster.push;

import org.springframework.modulith.ApplicationModule;
