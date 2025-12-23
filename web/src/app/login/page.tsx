"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect } from "react";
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
  const { status } = useAuth();
  const router = useRouter();
  const returnTo = useSearchParams().get("returnTo");

  useEffect(() => {
    rememberReturnTo(returnTo);
  }, [returnTo]);

  useEffect(() => {
    if (status === "authenticated") router.replace(consumeReturnTo());
  }, [status, router]);

  return (
    <main className="center-page">
      <div className="card hero">
        <div className="big">🍞</div>
        <h1>Toaster</h1>
        <p className="muted" style={{ margin: 0 }}>
          링크를 저장하고 iOS · Android · Mac · 웹 어디서든 이어서 보세요.
        </p>
        <SocialLoginButtons />
        <p className="faint" style={{ margin: 0 }}>처음이면 로그인과 함께 가입돼요.</p>
      </div>
    </main>
  );
}
