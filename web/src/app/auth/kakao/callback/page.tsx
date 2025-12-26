"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useRef, useState } from "react";
import { errorMessage } from "@/components/Notice";
import { ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth";
import { consumeKakaoIntent, consumeKakaoState, consumeReturnTo, kakaoRedirectUri, startKakaoLogin } from "@/lib/social";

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
  const { status, signInWithKakaoCode, linkKakaoCode } = useAuth();
  const [error, setError] = useState<string | null>(null);
  const [inUse, setInUse] = useState(false);
  const started = useRef(false); // 인가 코드는 한 번만 쓸 수 있다 (StrictMode 이중 실행 방지)
  const intent = useRef<string | null>(null);

  useEffect(() => {
    if (started.current) return;
    // 연결은 로그인된 상태(게스트)에서만: 새로고침 직후면 쿠키로 세션을 되살릴 때까지 기다린다
    intent.current ??= consumeKakaoIntent();
    if (intent.current === "link" && status === "loading") return;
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
    if (intent.current === "link") {
      if (status !== "authenticated") {
        setError("로그인이 풀렸어요. 다시 시작해주세요.");
        return;
      }
      linkKakaoCode(code, kakaoRedirectUri())
        .then(() => router.replace("/me?linked=KAKAO"))
        .catch((e) => {
          if (e instanceof ApiError && e.code === "SOCIAL_ACCOUNT_IN_USE") setInUse(true);
          setError(errorMessage(e));
        });
      return;
    }
    signInWithKakaoCode(code, kakaoRedirectUri())
      .then(() => router.replace(consumeReturnTo()))
      .catch((e) => setError(errorMessage(e)));
  }, [params, router, status, signInWithKakaoCode, linkKakaoCode]);

  return (
    <main className="center-page">
      <div className="card hero">
        {inUse ? (
          <>
            <div className="big">🔑</div>
            <p style={{ margin: 0 }}>이 카카오 계정은 이미 토스터에 가입돼 있어요.</p>
            <p className="faint" style={{ margin: 0 }}>그 계정으로 로그인하면 게스트로 저장한 내용은 옮겨지지 않아요.</p>
            <button className="btn btn-kakao" onClick={() => startKakaoLogin()}>그 카카오 계정으로 로그인</button>
            <Link className="btn btn-ghost" href="/me">게스트로 계속 쓰기</Link>
          </>
        ) : error ? (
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
