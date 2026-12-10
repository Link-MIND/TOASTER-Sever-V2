-- 탈퇴 처리가 사용자 id 로 지우거나 고치는 테이블에 인덱스가 없어 전체를 훑고 있었다.
--   sessions: DELETE ... WHERE user_id = ?   (uk_sessions_device_id 는 device_id 용)
--   shared_items: UPDATE ... SET added_by = NULL WHERE added_by = ?
CREATE INDEX idx_sessions_user ON sessions (user_id);
CREATE INDEX idx_shared_items_added_by ON shared_items (added_by);
