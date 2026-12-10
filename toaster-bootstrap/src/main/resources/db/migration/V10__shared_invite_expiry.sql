-- 초대 링크 만료 (기본 7일, share.domain.Invite.TTL). 퍼진 링크가 영원히 쓰이지 않게 한다.
-- 이미 있는 링크는 이 마이그레이션이 돈 때부터 7일을 준다 (바로 끊기지 않게).
ALTER TABLE shared_invites ADD COLUMN expires_at TIMESTAMP(6) WITH TIME ZONE;
UPDATE shared_invites SET expires_at = CURRENT_TIMESTAMP + INTERVAL '7' DAY;
ALTER TABLE shared_invites ALTER COLUMN expires_at SET NOT NULL;
