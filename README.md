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

구조·규칙(모듈 경계, 헥사고날 패키지, 테스트 방식)은 `CLAUDE.md` 에 있다.
