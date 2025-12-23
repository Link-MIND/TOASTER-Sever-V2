"use client";

import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { Sidebar } from "@/components/Sidebar";
import { useAuth } from "@/lib/auth";

export default function AppLayout({ children }: { children: ReactNode }) {
  const { status } = useAuth();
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
          <strong>🍞 Toaster</strong>
        </div>
        <main className="main">{children}</main>
      </div>
    </div>
  );
}
