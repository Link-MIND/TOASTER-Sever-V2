"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useRef, useState } from "react";
import { errorMessage } from "@/components/Notice";
import { useAuth } from "@/lib/auth";
import { consumeKakaoState, consumeReturnTo, kakaoRedirectUri } from "@/lib/social";

export default function KakaoCallbackPage() {
  return (
    <Suspense>
      <KakaoCallback />
    </Suspense>
  );
}

function KakaoCallback() {
  const params = useSearchParams();
  const router = useRouter();
  const { signInWithKakaoCode } = useAuth();
  const [error, setError] = useState<string | null>(null);
  const started = useRef(false); // 인가 코드는 한 번만 쓸 수 있다 (StrictMode 이중 실행 방지)

  useEffect(() => {
    if (started.current) return;
    started.current = true;
    const code = params.get("code");
    if (params.get("error") || !code) {
      setError("카카오 로그인이 취소되었어요.");
      return;
    }
    if (!consumeKakaoState(params.get("state"))) {
      setError("로그인 요청이 올바르지 않아요. 다시 시도해주세요.");
      return;
    }
    signInWithKakaoCode(code, kakaoRedirectUri())
      .then(() => router.replace(consumeReturnTo()))
      .catch((e) => setError(errorMessage(e)));
  }, [params, router, signInWithKakaoCode]);

  return (
    <main className="center-page">
      <div className="card hero">
        {error ? (
          <>
            <div className="big">🥲</div>
            <p>{error}</p>
            <Link className="btn btn-primary" href="/login">다시 로그인</Link>
          </>
        ) : (
          <>
            <div className="spinner" />
            <p className="muted">토스터를 예열하는 중…</p>
          </>
        )}
      </div>
    </main>
  );
}
