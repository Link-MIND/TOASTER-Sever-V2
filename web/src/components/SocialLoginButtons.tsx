"use client";

import { useState } from "react";
import { errorMessage } from "@/components/Notice";
import { useAuth } from "@/lib/auth";
import { APPLE_SERVICES_ID, KAKAO_REST_API_KEY, appleIdToken, rememberReturnTo, startKakaoLogin } from "@/lib/social";

/**
 * 카카오 / Apple 로 시작하기. 처음 로그인하는 사람은 서버가 바로 가입시키므로 회원가입 단계가 따로 없다.
 *
 * @param returnTo 로그인 뒤 돌아올 같은 사이트 경로. 카카오는 다른 사이트로 갔다가 돌아오므로 미리 기억해 둔다
 * @param action   버튼 문구 끝 (예: "시작하기", "시작하고 참여하기")
 */
export function SocialLoginButtons({ returnTo, action = "시작하기" }: { returnTo?: string; action?: string }) {
  const { signInWithApple } = useAuth();
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  function kakao() {
    if (returnTo) rememberReturnTo(returnTo);
    startKakaoLogin();
  }

  /** Apple 은 팝업이라 이 페이지에 머문다. 로그인되면 부르는 쪽이 상태 변화를 보고 이어서 진행한다 */
  async function apple() {
    setBusy(true);
    setError(null);
    try {
      await signInWithApple(await appleIdToken());
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      {KAKAO_REST_API_KEY && (
        <button className="btn btn-kakao" disabled={busy} onClick={kakao}>카카오로 {action}</button>
      )}
      {APPLE_SERVICES_ID && (
        <button className="btn btn-apple" disabled={busy} onClick={apple}> Apple로 {action}</button>
      )}
      {!KAKAO_REST_API_KEY && !APPLE_SERVICES_ID && (
        <p className="faint">로그인 키가 설정되지 않았어요. .env.local 의 NEXT_PUBLIC_KAKAO_REST_API_KEY / NEXT_PUBLIC_APPLE_SERVICES_ID 를 확인하세요.</p>
      )}
      {error && <p style={{ color: "var(--danger)", margin: 0 }}>{error}</p>}
    </>
  );
}
