const MINUTE = 60_000;
const HOUR = 60 * MINUTE;
const DAY = 24 * HOUR;

export type BurnState =
  | { kind: "saved" }
  | { kind: "burnt" }
  | { kind: "toasting"; soon: boolean; label: string };

/**
 * 공용 컬렉션 토스트의 상태. 서버의 SharedItem.isBurnt 와 같은 규칙:
 * 누군가 읽었으면(saved) 영구 보존, 아니면 burnsAt 이 지나면 탄다.
 */
export function burnState(item: { saved: boolean; burnsAt: string }, now: number = Date.now()): BurnState {
  if (item.saved) {
    return { kind: "saved" };
  }
  const left = Date.parse(item.burnsAt) - now;
  if (left <= 0) {
    return { kind: "burnt" };
  }
  if (left < HOUR) {
    return { kind: "toasting", soon: true, label: "곧 타요" };
  }
  if (left < DAY) {
    return { kind: "toasting", soon: true, label: `${Math.floor(left / HOUR)}시간 뒤 타요` };
  }
  const days = Math.floor(left / DAY);
  const hours = Math.floor((left % DAY) / HOUR);
  return { kind: "toasting", soon: false, label: hours > 0 ? `${days}일 ${hours}시간 뒤 타요` : `${days}일 뒤 타요` };
}

export function relativeTime(iso: string, now: number = Date.now()): string {
  const diff = now - Date.parse(iso);
  if (diff < MINUTE) return "방금";
  if (diff < HOUR) return `${Math.floor(diff / MINUTE)}분 전`;
  if (diff < DAY) return `${Math.floor(diff / HOUR)}시간 전`;
  if (diff < 2 * DAY) return "어제";
  if (diff < 30 * DAY) return `${Math.floor(diff / DAY)}일 전`;
  return new Date(iso).toLocaleDateString("ko-KR", { year: "numeric", month: "short", day: "numeric" });
}

/** http(s) 링크만 연다. javascript:, data: 같은 걸 저장해둬도 열리지 않게 */
export function isWebUrl(url: string): boolean {
  try {
    const { protocol } = new URL(url);
    return protocol === "https:" || protocol === "http:";
  } catch {
    return false;
  }
}

export function hostOf(url: string): string {
  try {
    return new URL(url).host.replace(/^www\./, "");
  } catch {
    return url;
  }
}

/** 초대 링크 만료까지 남은 시간: "6일 뒤 만료" / "5시간 뒤 만료" / "곧 만료" / "만료됨" */
export function expiryLabel(expiresAt: string, now: number = Date.now()): string {
  const left = Date.parse(expiresAt) - now;
  if (left <= 0) return "만료됨";
  const hours = Math.floor(left / 3_600_000);
  if (hours >= 24) return `${Math.floor(hours / 24)}일 뒤 만료`;
  if (hours >= 1) return `${hours}시간 뒤 만료`;
  return "곧 만료";
}
