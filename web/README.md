# Toaster Web

Toaster 웹 클라이언트 (Next.js 16 · React 19 · TanStack Query). 서버는 이 저장소 루트(Spring Boot 멀티모듈).

## 실행

```bash
# .env.local 에 API_ORIGIN, NEXT_PUBLIC_KAKAO_* 등을 채운다 (커밋하지 않는다)
npm install
npm run dev                  # http://localhost:3000 (Spring 서버는 API_ORIGIN 에서 실행 중이어야 함)
npm test                     # lib 단위 테스트 (node --test)
npm run build                # 타입 검사 + 운영 빌드
```

## 구조

| 경로 | 내용 |
|---|---|
| `/links` | 내 링크. `?c=<컬렉션id>` / `?c=unassigned`, `&read=unread|read` |
| `/shared`, `/shared/[id]` | 공용 컬렉션 · 탄 토스트 보관함 · 초대 링크(카톡/X) · 멤버 |
| `/i/[token]` | 초대 랜딩 (서버 렌더링, OG 태그). 로그인 안 했으면 여기서 바로 "카카오로 시작하고 참여하기" — 처음이면 가입, 돌아오면(`?join=1`) 자동 참여 |
| `/login`, `/auth/kakao/callback` | 카카오(인가 코드) / Apple(JS popup) 로그인 |
| `/me` | 로그아웃 · 탈퇴 |

- **같은 origin 프록시:** 브라우저는 `/api/*` 로만 요청하고 `next.config.ts` 의 rewrites 가 Spring 으로 넘긴다. CORS 가 필요 없고 refresh token 쿠키가 웹 도메인에 붙는다.
- **토큰:** access token 은 메모리에만(`src/lib/api.ts`), refresh token 은 서버가 심는 httpOnly 쿠키. 새로고침하면 `/api/v1/auth/web/reissue` 로 다시 받는다. 401 이 나면 한 번만 재발급하고 원래 요청을 다시 보낸다.
- **링크 열기:** 미리보기가 `frameable` 이면 옆 패널(iframe)로 펼치고, 아니면 새 탭. http(s) 가 아닌 링크와 우리 사이트 주소는 패널에 넣지 않는다.
- **설치형 앱(PWA):** `src/app/manifest.ts` + `public/icons/`. Chrome 은 주소창의 설치 아이콘, Safari 는 파일 > Dock에 추가. 서비스 워커는 일부러 없다 (로그인 데이터가 기기 캐시에 남지 않게, CSP `worker-src 'none'`).
- **보안 헤더:** `src/proxy.ts` 가 요청마다 nonce 로 CSP 를 건다 → 모든 페이지가 동적 렌더링. 나머지(HSTS, X-Frame-Options, Permissions-Policy, COOP)는 `next.config.ts`. 외부 스크립트/연결을 추가하면 CSP 도 같이 고쳐야 한다.

## 배포 체크리스트

1. Vercel / Cloudflare 등에 배포하고 `API_ORIGIN`, `SITE_URL` 설정.
2. 서버 환경변수: `WEB_ALLOWED_ORIGINS=https://<웹도메인>`, `INVITE_BASE_URL=https://<웹도메인>/i/`,
   `KAKAO_REST_API_KEY`, `KAKAO_CLIENT_SECRET`, `KAKAO_REDIRECT_URIS=https://<웹도메인>/auth/kakao/callback`,
   `APPLE_CLIENT_IDS` 에 웹용 Services ID 추가.
3. 카카오 콘솔: 플랫폼 > Web 사이트 도메인, 카카오 로그인 Redirect URI 등록. 공유를 쓰면 JavaScript 키.
4. Apple: Services ID 생성 → Sign in with Apple 도메인 / Return URL(`https://<웹도메인>/login`) 등록.
5. `public/.well-known/apple-app-site-association` 의 `REPLACE_TEAM_ID` 를 실제 Team ID 로. **새 iOS 앱이 초대 링크(`/i/*`)를 처리할 수 있게 된 뒤에** 채운다.
   지금 앱(같은 번들 ID)은 초대를 모르므로, 먼저 채우면 카카오톡에서 누른 초대가 옛 앱으로 열려 사라진다.
   `assetlinks.json` 은 비워 둔다 (구 Android 앱은 업데이트할 수 없고 초대 화면이 없어 웹으로 열려야 한다).
