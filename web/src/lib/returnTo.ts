/**
 * 로그인 뒤 돌아갈 경로를 같은 사이트 안으로만 제한한다 (오픈 리다이렉트 방지).
 *
 * 문자열 검사(`/` 로 시작, `//` 아님)만으로는 부족하다: 브라우저는 `/\evil.com` 을 `//evil.com` 으로,
 * `/\t/evil.com` 처럼 탭·줄바꿈이 섞인 것도 지운 뒤 해석해 다른 사이트로 간다.
 * 그래서 브라우저와 같은 규칙(WHATWG URL)으로 풀어 본 뒤 origin 이 그대로인지 확인하고, 정규화된 경로만 돌려준다.
 */
const BASE = "https://same-origin.invalid";

export function safeReturnPath(path: string | null | undefined): string | null {
  if (!path || !path.startsWith("/")) return null;
  let url: URL;
  try {
    url = new URL(path, BASE);
  } catch {
    return null;
  }
  if (url.origin !== BASE) return null;
  const normalized = url.pathname + url.search + url.hash;
  // 정규화 결과도 `//` 로 시작하면 다시 쓰일 때 외부로 해석된다
  return normalized.startsWith("//") ? null : normalized;
}
