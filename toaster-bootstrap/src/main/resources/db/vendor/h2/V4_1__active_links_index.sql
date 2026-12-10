-- H2(테스트) 용. 부분 인덱스·INCLUDE 를 지원하지 않아 같은 이름의 일반 인덱스로 맞춘다.
-- 운영 스키마는 db/vendor/postgresql 의 같은 버전 파일.
CREATE INDEX idx_links_owner_active ON links (owner_id, id);
DROP INDEX idx_links_owner_id_id;
