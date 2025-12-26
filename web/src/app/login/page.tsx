"use client";

import { Logo } from "@/components/Logo";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState } from "react";
import { errorMessage } from "@/components/Notice";
import { SocialLoginButtons } from "@/components/SocialLoginButtons";
import { useAuth } from "@/lib/auth";
import { consumeReturnTo, rememberReturnTo } from "@/lib/social";

export default function LoginPage() {
  return (
    <Suspense>
      <Login />
    </Suspense>
  );
}

function Login() {
  const { status, startAsGuest } = useAuth();
  const router = useRouter();
  const returnTo = useSearchParams().get("returnTo");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function guest() {
    setBusy(true);
    setError(null);
    try {
      await startAsGuest();   // 로그인되면 아래 effect 가 돌아갈 곳으로 보낸다
    } catch (e) {
      setError(errorMessage(e));
      setBusy(false);
    }
  }

  useEffect(() => {
    rememberReturnTo(returnTo);
  }, [returnTo]);

  useEffect(() => {
    if (status === "authenticated") router.replace(consumeReturnTo());
  }, [status, router]);

  return (
    <main className="center-page">
      <div className="card hero">
        <div className="big"><Logo size={64} /></div>
        <h1>Toaster</h1>
        <p className="muted" style={{ margin: 0 }}>
          링크를 저장하고 iOS · Android · Mac · 웹 어디서든 이어서 보세요.
        </p>
        <SocialLoginButtons />
        <p className="faint" style={{ margin: 0 }}>처음이면 로그인과 함께 가입돼요.</p>
        <button className="btn btn-ghost" disabled={busy} onClick={() => void guest()}>로그인 없이 시작하기</button>
        <p className="faint" style={{ margin: 0 }}>나중에 카카오를 연결하면 그대로 이어서 쓸 수 있어요.</p>
        {error && <p style={{ color: "var(--danger)", margin: 0 }}>{error}</p>}
      </div>
    </main>
  );
}
