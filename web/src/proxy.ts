import { NextResponse, type NextRequest } from "next/server";

/**
 * 페이지 요청마다 nonce 를 만들어 CSP 를 건다. Next 가 헤더에서 nonce 를 읽어 자기 스크립트에 붙이고,
 * 'strict-dynamic' 이라 그 스크립트가 불러오는 카카오/Apple SDK 도 허용된다. 그 밖의 인라인·외부 스크립트는 막힌다.
 */
export function proxy(request: NextRequest) {
  const nonce = Buffer.from(crypto.randomUUID()).toString("base64");
  const isDev = process.env.NODE_ENV === "development";

  const csp = [
    "default-src 'self'",
    `script-src 'self' 'nonce-${nonce}' 'strict-dynamic'${isDev ? " 'unsafe-eval'" : ""}`,
    // 개발 서버는 CSS 를 <style> 로 주입한다. 운영은 nonce 붙은 태그와 React 의 style 속성만
    isDev ? "style-src 'self' 'unsafe-inline'" : `style-src 'self' 'nonce-${nonce}'`,
    "style-src-attr 'unsafe-inline'",
    // 링크 미리보기 이미지는 어느 사이트에서든 온다 (https 만)
    "img-src 'self' data: blob: https:",
    "font-src 'self'",
    // API 는 같은 origin 의 /api 프록시로만. 카카오 SDK 가 쓰는 API 만 추가로 허용
    `connect-src 'self' https://kapi.kakao.com${isDev ? " ws:" : ""}`,
    // 읽기 패널(iframe)은 저장한 링크를 띄우므로 https 페이지만
    "frame-src https:",
    // 서비스 워커/워커 금지 → XSS 가 나도 워커로 눌러앉을 수 없다
    "worker-src 'none'",
    "manifest-src 'self'",
    "object-src 'none'",
    "base-uri 'none'",
    "form-action 'self' https://sharer.kakao.com",
    "frame-ancestors 'none'",
    ...(isDev ? [] : ["upgrade-insecure-requests"]),
  ].join("; ");

  const requestHeaders = new Headers(request.headers);
  requestHeaders.set("x-nonce", nonce);
  requestHeaders.set("Content-Security-Policy", csp);

  const response = NextResponse.next({ request: { headers: requestHeaders } });
  response.headers.set("Content-Security-Policy", csp);
  return response;
}

export const config = {
  matcher: [
    {
      // /api 는 Spring 으로 넘어가고, 정적 파일·아이콘·manifest 는 HTML 이 아니라 CSP 가 필요 없다
      source: "/((?!api|_next/static|_next/image|icons/|icon|apple-icon|manifest.webmanifest|og.png|\\.well-known).*)",
      missing: [
        { type: "header", key: "next-router-prefetch" },
        { type: "header", key: "purpose", value: "prefetch" },
      ],
    },
  ],
};
