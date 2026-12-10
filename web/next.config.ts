import type { NextConfig } from "next";

// 브라우저는 항상 같은 origin 의 /api 로 요청하고, Next 가 Spring 서버로 프록시한다.
// → CORS 가 필요 없고, refresh token 쿠키가 웹 도메인에 붙는다.
const apiOrigin = process.env.API_ORIGIN ?? "http://localhost:8080";
const isProd = process.env.NODE_ENV === "production";

const nextConfig: NextConfig = {
  reactStrictMode: true,
  // 운영 docker 이미지(web/Dockerfile)용: 실행에 필요한 파일만 .next/standalone 에 모은다. next dev 에는 영향 없음
  output: "standalone",
  poweredByHeader: false,
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${apiOrigin}/api/:path*` }];
  },
  async headers() {
    return [
      {
        // Universal Link 파일은 확장자 없이 application/json 으로 내려야 한다
        source: "/.well-known/apple-app-site-association",
        headers: [{ key: "Content-Type", value: "application/json" }],
      },
      {
        source: "/:path*",
        headers: [
          { key: "X-Content-Type-Options", value: "nosniff" },
          { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
          // 다른 사이트가 우리 화면을 iframe 에 넣지 못하게 (CSP frame-ancestors 를 모르는 옛 브라우저용)
          { key: "X-Frame-Options", value: "DENY" },
          // Apple 로그인 팝업이 opener 로 결과를 돌려줘야 해서 allow-popups
          { key: "Cross-Origin-Opener-Policy", value: "same-origin-allow-popups" },
          {
            key: "Permissions-Policy",
            value: "camera=(), microphone=(), geolocation=(), payment=(), usb=(), serial=(), bluetooth=(), browsing-topics=()",
          },
          ...(isProd ? [{ key: "Strict-Transport-Security", value: "max-age=63072000; includeSubDomains" }] : []),
        ],
      },
    ];
  },
};

export default nextConfig;
