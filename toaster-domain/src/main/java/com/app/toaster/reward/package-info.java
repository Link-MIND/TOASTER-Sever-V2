/**
 * 리워드 광고(AdMob). 광고를 끝까지 본 것이 AdMob 서버 검증(SSV)으로 확인된 뒤에만 보상을 적용한다.
 * 보상: 탄 토스트 되살리기, 곧 탈 토스트 7일 다시 시작, 공용 토스트를 내 링크에 저장, 컬렉션 한도 +5.
 * 실제 적용은 각 모듈의 공개 API(share.SharedToastRewardApi, link.LinkSaveApi, collection.CollectionApi)로 한다.
 */
@ApplicationModule(allowedDependencies = {"common", "share", "link", "collection"})
package com.app.toaster.reward;

import org.springframework.modulith.ApplicationModule;
