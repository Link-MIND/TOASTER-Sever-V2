-- ========== identity: 프로필 이미지 = 기본 아바타 고르기 ==========
-- 사진 업로드 대신 정해진 아바타 중 하나를 고른다 (identity.domain.Avatar 의 key, 예: 'crust'). NULL = 고르지 않음(기본 이미지).
-- users.profile_image_url 은 v2 에서 한 번도 쓰지 않았다(전부 NULL). 더 쓰지 않고, 나중에 따로 지운다.
-- V10(feat/invite-link-expiry 의 shared_invites.expires_at)보다 먼저 배포하면 Flyway 가 V10 을 거부하므로, V10 을 먼저 머지·배포한다.
ALTER TABLE users ADD COLUMN avatar VARCHAR(20);
