import type { MetadataRoute } from "next";

// 설치형 웹앱(PWA). 서비스 워커는 일부러 두지 않는다:
// 로그인한 사람의 링크 목록이 기기 캐시에 남지 않고, XSS 가 나도 워커로 눌러앉을 수 없다.
export default function manifest(): MetadataRoute.Manifest {
  return {
    id: "/",
    name: "Toaster",
    short_name: "Toaster",
    description: "링크를 저장하고, 친구들과 함께 굽는 공용 컬렉션.",
    lang: "ko",
    start_url: "/links",
    scope: "/",
    display: "standalone",
    background_color: "#f8f8f8",
    theme_color: "#f8f8f8",
    categories: ["productivity", "social"],
    prefer_related_applications: false,
    icons: [
      { src: "/icons/icon-192-v2.png", sizes: "192x192", type: "image/png", purpose: "any" },
      { src: "/icons/icon-512-v2.png", sizes: "512x512", type: "image/png", purpose: "any" },
      { src: "/icons/icon-maskable-512-v2.png", sizes: "512x512", type: "image/png", purpose: "maskable" },
    ],
    shortcuts: [
      { name: "안 읽은 링크", url: "/links?read=unread" },
      { name: "공용 컬렉션", url: "/shared" },
    ],
  };
}
