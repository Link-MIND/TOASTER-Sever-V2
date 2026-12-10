# TOASTER-Server-V2

링크를 저장하고 iOS / Android / macOS / 웹에서 동기화해 보는 **토스터** 서버와 웹 클라이언트.

| 경로 | 내용 |
|---|---|
| `toaster-common` · `toaster-domain` · `toaster-api` · `toaster-batch` · `toaster-bootstrap` | 서버 (Java 25, Spring Boot 4.1, Spring Modulith, PostgreSQL) |
| `web/` | 웹 클라이언트 (Next.js) — `web/README.md` |

## 실행

```bash
# .env 에 docker-compose.yml 이 쓰는 값(DB_PASSWORD, JWT_SECRET …)을 채운다 (커밋하지 않는다)
docker compose up -d --build      # Postgres + 앱
./gradlew --no-build-cache --rerun-tasks clean test
```

## ERD

PostgreSQL 표 20개. 모듈(최상위 패키지)마다 자기 표만 갖고, **모듈 사이에는 FK 없이 id 값으로만 참조한다** (점선).
컬럼·키·인덱스까지 모두 보려면 [`docs/erd.md`](docs/erd.md).

```mermaid
erDiagram
    users ||--o{ social_accounts : ""
    users ||--o{ devices : ""
    users ||--o{ sessions : ""
    devices ||--o| sessions : ""

    users ||..o{ links : "owner_id"
    links ||--o{ link_collections : ""
    collections ||..o{ link_collections : "collection_id"
    users ||..o{ collections : "owner_id"
    users ||..o| collection_slot_bonus : "owner_id"

    users ||..o{ shared_members : "user_id"
    shared_collections ||--o{ shared_members : ""
    shared_collections ||--o{ shared_invites : ""
    shared_collections ||--o{ shared_items : ""
    shared_items ||--o{ shared_item_reads : ""
    shared_items ||--o{ shared_item_alerts : ""
    shared_items ||--o{ shared_item_reports : ""

    users ||..o{ reward_tickets : "user_id"
    shared_items |o..o{ reward_tickets : "item_id"
    users ||..o{ legacy_user_map : "user_id"
```

| 모듈 | 표 |
|---|---|
| identity | `users` `social_accounts` `devices` `sessions` |
| link | `links` `link_collections` `link_previews` |
| collection | `collections` `collection_slot_bonus` |
| share | `shared_collections` `shared_members` `shared_invites` `shared_items` `shared_item_reads` `shared_item_alerts` `shared_item_reports` |
| reward | `reward_tickets` |
| legacy | `legacy_user_map` `legacy_home_sites` `legacy_home_links` (구 앱 호환, 지원이 끝나면 삭제) |
