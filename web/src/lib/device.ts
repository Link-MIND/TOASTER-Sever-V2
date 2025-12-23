const KEY = "toaster.deviceKey";

/**
 * 브라우저 하나를 기기 하나로 취급한다 (서버의 devices / sessions 가 기기 단위).
 * 사이트 데이터를 지우면 새 기기로 로그인된다.
 */
export function deviceKey(): string {
  try {
    const existing = localStorage.getItem(KEY);
    if (existing) return existing;
    const created = `web-${crypto.randomUUID()}`;
    localStorage.setItem(KEY, created);
    return created;
  } catch {
    return `web-${crypto.randomUUID()}`;
  }
}
