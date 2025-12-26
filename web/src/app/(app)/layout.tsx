"use client";

import { Logo } from "@/components/Logo";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { Sidebar } from "@/components/Sidebar";
import { useAuth } from "@/lib/auth";

export default function AppLayout({ children }: { children: ReactNode }) {
  const { status, isGuest } = useAuth();
  const router = useRouter();
  const pathname = usePathname();
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    if (status === "anonymous") {
      const here = `${window.location.pathname}${window.location.search}`;
      router.replace(`/login?returnTo=${encodeURIComponent(here)}`);
    }
  }, [status, router]);

  useEffect(() => setMenuOpen(false), [pathname]);

  if (status !== "authenticated") {
    return (
      <main className="center-page">
        <div className="spinner" />
      </main>
    );
  }
  return (
    <div className="shell">
      <Sidebar open={menuOpen} />
      {menuOpen && <div className="scrim" onClick={() => setMenuOpen(false)} />}
      <div>
        <div className="mobile-bar">
          <button className="btn btn-sm btn-icon" aria-label="메뉴" onClick={() => setMenuOpen(true)}>☰</button>
          <Logo size={24} /><strong>Toaster</strong>
        </div>
        {isGuest && pathname !== "/me" && (
          <div className="card" style={{ margin: "12px 16px 0", padding: "10px 14px", display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap", background: "var(--butter-soft)" }}>
            <span style={{ flex: 1, minWidth: 200 }}>게스트로 쓰는 중이에요. 계정을 연결해야 다른 기기에서도 이어서 볼 수 있어요.</span>
            <Link className="btn btn-sm btn-primary" href="/me">계정 연결하기</Link>
          </div>
        )}
        <main className="main">{children}</main>
      </div>
    </div>
  );
}
