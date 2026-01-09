package com.app.toaster.legacy.application.port.out;

import java.util.List;

/**
 * 구 앱 홈 카드 내용. 레거시처럼 DB 에 직접 넣어 두고 읽기만 한다 (V9 legacy_home_sites, legacy_home_links).
 */
public interface LegacyHomeCardPort {

    /** id 순 */
    List<Site> sites();

    /** id 순 */
    List<Link> links();

    /** @param image 웹 public/legacy/ 안 파일 이름, 없으면 null */
    record Site(long id, String title, String sub, String image, String url) {
    }

    /** @param image 웹 public/legacy/ 안 파일 이름, 없으면 null */
    record Link(long id, String title, String image, String url) {
    }
}
