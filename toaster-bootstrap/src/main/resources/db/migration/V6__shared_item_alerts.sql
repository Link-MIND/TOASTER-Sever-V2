-- ========== share: 탈 토스트 알림 ==========
-- 어떤 토스트에 어떤 알림(ABOUT_TO_BURN: 24시간 안에 탐 / BURNT: 탔음)을 보냈는지.
-- burns_at 까지 키에 넣어서, 다시 올려 타이머가 새로 시작되면 같은 알림을 다시 보낼 수 있게 한다.
CREATE TABLE shared_item_alerts (
    item_id  BIGINT                      NOT NULL REFERENCES shared_items (id) ON DELETE CASCADE,
    kind     VARCHAR(20)                 NOT NULL,
    burns_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    sent_at  TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    PRIMARY KEY (item_id, kind, burns_at)
);

-- 알림 작업은 컬렉션과 상관없이 "곧/방금 타는 토스트" 를 burns_at 범위로 찾는다
CREATE INDEX idx_shared_items_burns_at ON shared_items (burns_at);
