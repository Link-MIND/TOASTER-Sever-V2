# ERD

PostgreSQL 스키마. 스키마를 바꾸면 이 문서도 함께 고친다.

**읽는 법**
- 실선 = 같은 모듈 안의 FK 제약, 점선 = id 값으로만 참조 (FK 없음)
- `PK` 기본키 · `FK` 외래키 · `UK` 유일 (여러 컬럼이 함께 유일하면 각 컬럼에 표시)
- 시각은 모두 `TIMESTAMP(6) WITH TIME ZONE` (아래에서는 `timestamptz`)

모듈(최상위 패키지)마다 자기 표만 가진다. **모듈 사이에는 FK 를 걸지 않고 id 값으로만 참조한다.**
그래서 identity 밖의 표가 `users.id` 를 가리키는 컬럼에도 DB 제약이 없다 ([아래 목록](#모듈-밖에서-usersid-를-가리키는-컬럼)).

| 모듈 | 표 |
|---|---|
| identity | `users` `social_accounts` `devices` `sessions` |
| link | `links` `link_collections` `link_previews` |
| collection | `collections` `collection_slot_bonus` |
| share | `shared_collections` `shared_members` `shared_invites` `shared_items` `shared_item_reads` `shared_item_alerts` `shared_item_reports` |
| reward | `reward_tickets` |
| legacy | `legacy_user_map` `legacy_home_sites` `legacy_home_links` |

push 모듈은 자기 표가 없고 identity 의 `devices` 를 쓴다.

## identity · 로그인과 기기

```mermaid
erDiagram
    users ||--o{ social_accounts : "user_id"
    users ||--o{ devices : "user_id"
    users ||--o{ sessions : "user_id"
    devices ||--o| sessions : "device_id"

    users {
        bigint id PK
        varchar(50) nickname
        varchar(2048) profile_image_url "NULL"
        timestamptz created_at
    }
    social_accounts {
        bigint id PK
        bigint user_id FK
        varchar(20) provider UK "KAKAO, APPLE"
        varchar(255) subject UK
        timestamptz created_at
    }
    devices {
        bigint id PK
        bigint user_id FK, UK
        varchar(64) device_key UK "클라이언트가 만든 설치 id"
        varchar(20) platform "IOS, ANDROID, MACOS, WEB"
        varchar(512) push_token "NULL"
        boolean push_enabled
        timestamptz last_seen_at
    }
    sessions {
        bigint id PK
        bigint user_id FK
        bigint device_id FK, UK "기기당 하나"
        varchar(64) refresh_token_hash UK "SHA-256, 원문은 저장 안 함"
        timestamptz expires_at
    }
```

- 소셜 계정이 없는 사용자 = 게스트. 다시 들어올 수 없는 게스트(소셜 계정·세션 없음, 만든 지 하루)는 매일 정리한다.

## link · collection

```mermaid
erDiagram
    links ||--o{ link_collections : "link_id"
    collections ||..o{ link_collections : "collection_id (FK 없음)"

    links {
        bigint id PK
        bigint owner_id UK "users.id"
        varchar(2048) url
        varchar(64) active_url_hash UK "NULL, 살아 있을 때만 값"
        varchar(200) title "NULL"
        timestamptz read_at "NULL"
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at "NULL, 톰스톤"
    }
    link_collections {
        bigint link_id PK, FK
        bigint collection_id PK "collections.id"
        bigint owner_id "users.id"
        timestamptz added_at
    }
    link_previews {
        varchar(64) url_hash PK "URL 의 SHA-256"
        varchar(500) title "NULL"
        varchar(1000) description "NULL"
        varchar(2048) image_url "NULL"
        varchar(200) site_name "NULL"
        boolean frameable
        timestamptz fetched_at
    }
    collections {
        bigint id PK
        bigint owner_id UK "users.id"
        varchar(30) title
        varchar(30) active_title UK "NULL, 살아 있을 때만 값"
        int sort_order
        timestamptz last_opened_at "NULL"
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at "NULL, 톰스톤"
    }
    collection_slot_bonus {
        bigint owner_id PK "users.id"
        int bonus "광고로 늘린 칸"
        timestamptz updated_at
    }
```

- 링크가 어느 컬렉션에 담겼는지(M:N)는 link 모듈이 가진다.
- `link_previews` 는 URL 별 OG 캐시라 사용자끼리 공유한다.
- 컬렉션 한도 = 기본 10 + `collection_slot_bonus.bonus` (최대 200).

## share · 공용 컬렉션

```mermaid
erDiagram
    shared_collections ||--o{ shared_members : "collection_id"
    shared_collections ||--o{ shared_invites : "collection_id"
    shared_collections ||--o{ shared_items : "collection_id"
    shared_items ||--o{ shared_item_reads : "item_id"
    shared_items ||--o{ shared_item_alerts : "item_id (CASCADE)"
    shared_items ||--o{ shared_item_reports : "item_id (CASCADE)"

    shared_collections {
        bigint id PK
        bigint owner_id "users.id"
        varchar(30) title
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at "NULL"
    }
    shared_members {
        bigint collection_id PK, FK
        bigint user_id PK "users.id"
        varchar(10) role "OWNER, EDITOR, VIEWER"
        timestamptz joined_at
    }
    shared_invites {
        bigint id PK
        bigint collection_id FK
        varchar(64) token UK "초대 URL 에 실리는 난수"
        varchar(10) role
        bigint created_by "users.id"
        timestamptz created_at
        timestamptz expires_at "만든 때 + 7일"
        timestamptz revoked_at "NULL"
    }
    shared_items {
        bigint id PK
        bigint collection_id FK, UK
        varchar(2048) url
        varchar(64) active_url_hash UK "NULL"
        varchar(200) title "NULL"
        bigint added_by "NULL, users.id (탈퇴하면 NULL)"
        timestamptz added_at
        timestamptz burns_at "이때까지 아무도 안 읽으면 탐"
        timestamptz first_read_at "NULL, 올린 사람 읽음은 안 침"
        timestamptz updated_at
        timestamptz deleted_at "NULL"
    }
    shared_item_reads {
        bigint item_id PK, FK
        bigint user_id PK "users.id"
        timestamptz read_at
    }
    shared_item_alerts {
        bigint item_id PK, FK
        varchar(20) kind PK "ABOUT_TO_BURN, BURNT"
        timestamptz burns_at PK
        timestamptz sent_at
    }
    shared_item_reports {
        bigint item_id PK, FK
        bigint reporter_id PK "users.id"
        varchar(30) reason "SPAM, PHISHING_OR_MALWARE, INAPPROPRIATE, OTHER"
        timestamptz created_at
    }
```

- 탄 토스트는 저장하지 않고 계산한다: `first_read_at IS NULL AND burns_at <= now`.
- 알림 기록 키에 `burns_at` 이 있어서 다시 올려 타이머가 새로 시작되면 다시 보낸다.
- 서로 다른 3명이 신고하면 아이템을 숨긴다(소프트 삭제).

## reward · 리워드 광고

```mermaid
erDiagram
    shared_collections ||..o{ reward_tickets : "collection_id (FK 없음)"
    shared_items ||..o{ reward_tickets : "item_id (FK 없음)"

    reward_tickets {
        bigint id PK
        varchar(32) token UK "광고 custom_data 에 싣는 값"
        bigint user_id "users.id"
        varchar(40) action "REVIVE_BURNT_TOAST, EXTEND_TOAST, SAVE_TOAST_TO_MY_LINKS, ADD_COLLECTION_SLOTS"
        bigint collection_id "NULL"
        bigint item_id "NULL"
        varchar(10) status "PENDING, EARNED, COMPLETED"
        varchar(128) transaction_id UK "NULL, AdMob 보상 id"
        timestamptz created_at
        timestamptz earned_at "NULL"
        timestamptz completed_at "NULL"
    }
```

- PENDING(티켓) → EARNED(AdMob SSV 서명 확인) → COMPLETED(완료하기 때 보상 적용). 30일 지나면 정리한다.

## legacy · 구 앱 호환

```mermaid
erDiagram
    legacy_user_map {
        varchar(10) source PK "IOS, ANDROID"
        bigint legacy_user_id PK
        bigint user_id "users.id"
        varchar(64) legacy_refresh_token_hash "NULL, 한 번 바꾸면 지움"
    }
    legacy_home_sites {
        bigint id PK
        varchar(100) title
        varchar(50) sub "NULL"
        varchar(200) image "NULL, 웹 public/legacy/ 파일 이름"
        varchar(2048) url
    }
    legacy_home_links {
        bigint id PK "이 순서로 매주 3개"
        varchar(200) title
        varchar(200) image "NULL"
        varchar(2048) url
    }
```

- 업데이트할 수 없는 구 앱을 위한 표다. 구 앱 지원을 끝낼 때 legacy 모듈과 함께 지운다.

## 모듈 밖에서 `users.id` 를 가리키는 컬럼

FK 가 없으므로 탈퇴(`UserWithdrawn` 이벤트) 때 각 모듈이 자기 표를 지우거나 고친다.

| 모듈 | 컬럼 |
|---|---|
| link | `links.owner_id`, `link_collections.owner_id` |
| collection | `collections.owner_id`, `collection_slot_bonus.owner_id` |
| share | `shared_collections.owner_id`, `shared_members.user_id`, `shared_invites.created_by`, `shared_items.added_by`, `shared_item_reads.user_id`, `shared_item_reports.reporter_id` |
| reward | `reward_tickets.user_id` |
| legacy | `legacy_user_map.user_id` |

## 설계 규칙

- **소프트 삭제와 `active_*` 유일 키**: `links`·`collections`·`shared_items` 는 지울 때 `deleted_at` 톰스톤을 남기고 `updated_at` 을 올린다(동기화). 살아 있는 행만 `active_url_hash`·`active_title` 값을 가져서, NULL 끼리는 겹쳐도 되는 UNIQUE 로 "같은 URL·같은 이름은 하나"를 지킨다.
- **JPA 연관관계를 쓰지 않는다**: 다른 애그리거트는 id(`long`)로만 참조한다.

## 인덱스와 유일 키

| 이름 | 컬럼 | 쓰는 곳 |
|---|---|---|
| `uk_social_accounts_provider_subject` | `social_accounts (provider, subject)` | 소셜 로그인 때 계정 찾기 |
| `idx_social_accounts_user_id` | `social_accounts (user_id)` | 사용자의 연결 계정 |
| `uk_devices_user_device_key` | `devices (user_id, device_key)` | 같은 설치는 한 행 |
| `uk_sessions_refresh_token_hash` | `sessions (refresh_token_hash)` | 재발급 때 세션 찾기 |
| `uk_sessions_device_id` | `sessions (device_id)` | 기기당 세션 하나 |
| `idx_sessions_user` | `sessions (user_id)` | 탈퇴 · 만료 정리 |
| `uk_links_owner_active_url_hash` | `links (owner_id, active_url_hash)` | 사용자당 같은 URL 하나 |
| `idx_links_owner_active` | `links (owner_id, id) INCLUDE (read_at, created_at) WHERE deleted_at IS NULL` | 목록·개수·주간 통계를 인덱스만으로 (PostgreSQL 전용 부분 인덱스) |
| `idx_links_owner_updated` | `links (owner_id, updated_at, id)` | 동기화 피드 |
| `idx_link_collections_owner_collection` | `link_collections (owner_id, collection_id, link_id)` | 컬렉션별 링크·개수 |
| `uk_collections_owner_active_title` | `collections (owner_id, active_title)` | 사용자당 같은 이름 하나 |
| `idx_collections_owner_updated` | `collections (owner_id, updated_at, id)` | 동기화 피드 |
| `idx_shared_members_user` | `shared_members (user_id)` | 내 공용 컬렉션 · 탈퇴 |
| `uk_shared_invites_token` | `shared_invites (token)` | 초대 링크 열기 |
| `idx_shared_invites_collection` | `shared_invites (collection_id)` | 컬렉션의 초대 목록 |
| `uk_shared_items_collection_active_url_hash` | `shared_items (collection_id, active_url_hash)` | 컬렉션당 같은 URL 하나 |
| `idx_shared_items_collection_id` | `shared_items (collection_id, id)` | 아이템 목록 |
| `idx_shared_items_collection_updated` | `shared_items (collection_id, updated_at, id)` | 동기화 피드 |
| `idx_shared_items_added_by` | `shared_items (added_by)` | 탈퇴 때 `added_by = NULL` |
| `idx_shared_items_burns_at` | `shared_items (burns_at)` | 5분마다 탈 토스트 알림 |
| `idx_shared_item_reads_user` | `shared_item_reads (user_id)` | 탈퇴 |
| `idx_shared_item_reports_reporter` | `shared_item_reports (reporter_id)` | 탈퇴 때 신고 삭제 |
| `uk_reward_tickets_token` | `reward_tickets (token)` | 완료하기 · SSV 콜백 |
| `uk_reward_tickets_transaction` | `reward_tickets (transaction_id)` | 같은 보상 두 번 적용 막기 |
| `idx_reward_tickets_user_earned` | `reward_tickets (user_id, earned_at)` | 하루 10번 한도 |
| `idx_legacy_user_map_user` | `legacy_user_map (user_id)` | 탈퇴 때 대응 삭제 |
