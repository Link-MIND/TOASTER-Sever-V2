-- ========== share: 공용 아이템 신고 ==========
-- 멤버가 다른 사람이 올린 링크를 신고한다. 한 사람이 한 아이템에 한 번. 신고한 사람이 3명이 되면 아이템을 숨긴다(소프트 삭제).
-- reporter_id 는 identity 의 사용자 id (다른 컨텍스트라 FK 없음). 탈퇴하면 그 사람의 신고를 지운다.
CREATE TABLE shared_item_reports (
    item_id     BIGINT                      NOT NULL REFERENCES shared_items (id) ON DELETE CASCADE,
    reporter_id BIGINT                      NOT NULL,
    reason      VARCHAR(30)                 NOT NULL,
    created_at  TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    PRIMARY KEY (item_id, reporter_id)
);

-- 탈퇴 때 reporter_id 로 지운다
CREATE INDEX idx_shared_item_reports_reporter ON shared_item_reports (reporter_id);
