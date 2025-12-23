-- ========== legacy (구 앱 호환) ==========
-- 레거시는 iOS / Android 가 DB 를 따로 써서 user_id 가 서로 겹친다. 이관할 때 v2 id 를 새로 매기고 대응을 남긴다.
-- 업데이트할 수 없는 Android 앱이 들고 있는 레거시 토큰(userId 클레임)을 v2 사용자로 바꿀 때 쓴다.
-- source: IOS / ANDROID. 컨텍스트 간이라 users 에 FK 를 걸지 않는다.
-- legacy_refresh_token_hash: 레거시가 user 행에 저장해 두던 refresh token 의 SHA-256 hex. 레거시처럼 "마지막으로 발급한 것만"
-- 받기 위해 남기고, v2 토큰으로 한 번 바꾸면 NULL 로 지운다 (같은 레거시 토큰을 두 번 쓸 수 없다).
CREATE TABLE legacy_user_map (
    source                    VARCHAR(10) NOT NULL,
    legacy_user_id            BIGINT      NOT NULL,
    user_id                   BIGINT      NOT NULL,
    legacy_refresh_token_hash VARCHAR(64),
    PRIMARY KEY (source, legacy_user_id)
);
CREATE INDEX idx_legacy_user_map_user ON legacy_user_map (user_id);
