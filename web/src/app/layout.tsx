import type { Metadata, Viewport } from "next";
import localFont from "next/font/local";
import { connection } from "next/server";
import type { ReactNode } from "react";
import { Providers } from "./providers";
import "./globals.css";

/**
 * iOS 앱과 같은 SUIT (TOASTER-iOS/Global/Resources/Fonts, SIL OFL). 같은 origin 에서 내려주므로 CSP font-src 'self' 그대로.
 * 다섯 굵기를 합치면 1.7MB 라 미리 받지 않고(preload: false) 받는 동안 시스템 글꼴로 보여준다.
 */
const suit = localFont({
  src: [
    { path: "./fonts/SUIT-Regular.otf", weight: "400" },
    { path: "./fonts/SUIT-Medium.otf", weight: "500" },
    { path: "./fonts/SUIT-SemiBold.otf", weight: "600" },
    { path: "./fonts/SUIT-Bold.otf", weight: "700" },
    { path: "./fonts/SUIT-ExtraBold.otf", weight: "800" },
  ],
  variable: "--font-suit",
  display: "swap",
  preload: false,
});

export const metadata: Metadata = {
  metadataBase: new URL(process.env.SITE_URL ?? "http://localhost:3000"),
  title: { default: "Toaster", template: "%s · Toaster" },
  description: "링크를 저장하고, 친구들과 함께 굽는 공용 컬렉션. 7일 안에 아무도 안 읽으면 토스트가 타버려요.",
  openGraph: { siteName: "Toaster", images: ["/og.png"] },
  // Safari "Dock에 추가" / iOS 홈 화면 앱
  appleWebApp: { capable: true, title: "Toaster", statusBarStyle: "default" },
};

export const viewport: Viewport = {
  themeColor: [
    { media: "(prefers-color-scheme: light)", color: "#f8f8f8" },
    { media: "(prefers-color-scheme: dark)", color: "#121212" },
  ],
};

export default async function RootLayout({ children }: { children: ReactNode }) {
  // CSP nonce 는 요청마다 달라서 정적 HTML 에는 넣을 수 없다 → 모든 페이지를 요청 시점에 렌더링
  await connection();
  return (
    <html lang="ko" className={suit.variable}>
      <body>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
