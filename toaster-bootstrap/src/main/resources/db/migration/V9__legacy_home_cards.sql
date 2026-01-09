-- ========== legacy: 구 앱 홈 카드 ==========
-- 구 앱 홈의 "이주의 추천 사이트"(/sites)와 "이주의 링크"(/toast/week). 레거시 서버도 DB 에 직접 넣어 쓰던 내용이라
-- 테이블만 만들고 내용은 운영 DB 에 따로 넣는다 (저장소에 두지 않는다). 비어 있으면 구 앱 홈에 카드가 없다.
-- image = 웹 public/legacy/ 안 파일 이름 (toaster.legacy.home-image-base-url 뒤에 붙인다). 구 앱 지원을 끝낼 때 legacy 모듈과 함께 지운다.
CREATE TABLE legacy_home_sites (
    id    BIGINT        PRIMARY KEY,
    title VARCHAR(100)  NOT NULL,
    sub   VARCHAR(50),
    image VARCHAR(200),
    url   VARCHAR(2048) NOT NULL
);

-- id 순서대로 매주(한국 시간 월요일) 3개씩 돌아가며 보여준다
CREATE TABLE legacy_home_links (
    id    BIGINT        PRIMARY KEY,
    title VARCHAR(200)  NOT NULL,
    image VARCHAR(200),
    url   VARCHAR(2048) NOT NULL
);
