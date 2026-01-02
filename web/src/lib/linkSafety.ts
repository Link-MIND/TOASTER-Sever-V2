/**
 * 공용 컬렉션 링크를 열기 전에 보여줄 "진짜 주소". 사이트가 스스로 적는 og:site_name 은 믿지 않는다.
 * URL 의 hostname 은 브라우저가 ASCII(punycode)로 돌려주므로, 비슷한 글자를 섞은 도메인은 xn-- 로 드러난다.
 */
export function linkHost(url: string): { host: string; warning: string | null } {
  let host: string;
  try {
    host = new URL(url).hostname.replace(/^www\./, "");
  } catch {
    return { host: url, warning: "주소 형식이 이상해요" };
  }
  if (host.split(".").some((label) => label.startsWith("xn--"))) {
    return { host, warning: "다른 나라 글자가 섞인 주소예요. 비슷하게 생긴 가짜 사이트일 수 있어요" };
  }
  if (/^\d{1,3}(\.\d{1,3}){3}$/.test(host) || host.startsWith("[")) {
    return { host, warning: "도메인 없이 숫자 주소(IP)로 된 링크예요" };
  }
  return { host, warning: null };
}

const TRUSTED_KEY = "toaster.trustedHosts";

/** "이 사이트는 다시 묻지 않기" 를 고른 주소 (이 브라우저에만) */
export function isTrustedHost(host: string): boolean {
  try {
    return (JSON.parse(localStorage.getItem(TRUSTED_KEY) ?? "[]") as string[]).includes(host);
  } catch {
    return false;
  }
}

export function trustHost(host: string) {
  try {
    const hosts = new Set(JSON.parse(localStorage.getItem(TRUSTED_KEY) ?? "[]") as string[]);
    hosts.add(host);
    localStorage.setItem(TRUSTED_KEY, JSON.stringify([...hosts].slice(-200)));
  } catch {
    // 저장이 안 되면 다음에 다시 묻는다
  }
}
