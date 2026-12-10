-- PostgreSQL 전용 (H2 는 db/vendor/h2 의 같은 버전 파일을 쓴다).
--
-- 화면에 보이는 쿼리는 전부 "내 살아있는 링크" (owner_id = ? AND deleted_at IS NULL) 를 대상으로 한다.
-- 톰스톤을 뺀 부분 인덱스에 read_at, created_at 을 실어두면
--   - 목록:            owner_id 로 좁힌 뒤 id 역순으로 바로 걷고, 읽음 필터도 인덱스에서 거른다
--   - 개수/미분류/주간: 테이블을 읽지 않고 인덱스만으로 센다 (index-only scan)
-- 헤비 유저(링크 3만 개) 측정: 개수 59ms → 4ms, 이번 주 통계 34ms → 1ms.
CREATE INDEX idx_links_owner_active ON links (owner_id, id) INCLUDE (read_at, created_at) WHERE deleted_at IS NULL;

-- 위 인덱스와 idx_links_owner_updated(owner_id 로 시작) 가 역할을 모두 덮는다. 쓰기 비용만 남아 지운다.
DROP INDEX idx_links_owner_id_id;
