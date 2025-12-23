import { loadScript } from "./script.ts";

export const KAKAO_REST_API_KEY = process.env.NEXT_PUBLIC_KAKAO_REST_API_KEY ?? "";
export const KAKAO_JS_KEY = process.env.NEXT_PUBLIC_KAKAO_JS_KEY ?? "";
export const APPLE_SERVICES_ID = process.env.NEXT_PUBLIC_APPLE_SERVICES_ID ?? "";

const STATE_KEY = "toaster.oauthState";
const RETURN_KEY = "toaster.returnTo";

export function kakaoRedirectUri(): string {
  return `${window.location.origin}/auth/kakao/callback`;
}

/** 로그인 후 돌아갈 곳 (예: 초대 페이지). 같은 사이트 경로만 허용한다. */
export function rememberReturnTo(path: string | null) {
  if (path && path.startsWith("/") && !path.startsWith("//")) {
    sessionStorage.setItem(RETURN_KEY, path);
  }
}

export function consumeReturnTo(): string {
  const path = sessionStorage.getItem(RETURN_KEY);
  sessionStorage.removeItem(RETURN_KEY);
  return path && path.startsWith("/") && !path.startsWith("//") ? path : "/links";
}

/** 카카오 인가 페이지로 이동. 돌아오면 /auth/kakao/callback 이 code 를 서버에 넘긴다. */
export function startKakaoLogin() {
  const state = crypto.randomUUID();
  sessionStorage.setItem(STATE_KEY, state);
  const params = new URLSearchParams({
    client_id: KAKAO_REST_API_KEY,
    redirect_uri: kakaoRedirectUri(),
    response_type: "code",
    state,
  });
  window.location.assign(`https://kauth.kakao.com/oauth/authorize?${params}`);
}

/** CSRF: 우리가 시작한 로그인에서 돌아온 것인지 확인 */
export function consumeKakaoState(state: string | null): boolean {
  const expected = sessionStorage.getItem(STATE_KEY);
  sessionStorage.removeItem(STATE_KEY);
  return expected !== null && expected === state;
}

type AppleID = {
  auth: {
    init(config: { clientId: string; scope: string; redirectURI: string; usePopup: boolean; state?: string }): void;
    signIn(): Promise<{ authorization: { id_token: string } }>;
  };
};

/** Sign in with Apple JS (popup). 성공하면 identity token(id_token) 을 돌려준다. */
export async function appleIdToken(): Promise<string> {
  await loadScript("https://appleid.cdn-apple.com/appleauth/static/jsapi/appleid/1/ko_KR/appleid.auth.js");
  const AppleID = (window as unknown as { AppleID: AppleID }).AppleID;
  AppleID.auth.init({ clientId: APPLE_SERVICES_ID, scope: "", redirectURI: `${window.location.origin}/login`, usePopup: true });
  const result = await AppleID.auth.signIn();
  return result.authorization.id_token;
}

type KakaoSdk = {
  isInitialized(): boolean;
  init(key: string): void;
  Share: { sendDefault(template: unknown): void };
};

/** 카카오톡 공유 (피드 템플릿). 앱이 없는 사람은 링크의 웹 페이지로 들어온다. */
export async function shareToKakao(input: { title: string; description: string; url: string; imageUrl: string }) {
  await loadScript("https://t1.kakaocdn.net/kakao_js_sdk/2.8.3/kakao.min.js");
  const Kakao = (window as unknown as { Kakao: KakaoSdk }).Kakao;
  if (!Kakao.isInitialized()) Kakao.init(KAKAO_JS_KEY);
  Kakao.Share.sendDefault({
    objectType: "feed",
    content: {
      title: input.title,
      description: input.description,
      imageUrl: input.imageUrl,
      link: { mobileWebUrl: input.url, webUrl: input.url },
    },
    buttons: [{ title: "참여하기", link: { mobileWebUrl: input.url, webUrl: input.url } }],
  });
}

export function xShareUrl(text: string, url: string): string {
  return `https://x.com/intent/post?${new URLSearchParams({ text, url })}`;
}
