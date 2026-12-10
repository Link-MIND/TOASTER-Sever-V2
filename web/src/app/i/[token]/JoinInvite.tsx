"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { useEffect, useRef, useState } from "react";
import { errorMessage } from "@/components/Notice";
import { SocialLoginButtons } from "@/components/SocialLoginButtons";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth";

/**
 * 초대받은 사람: 로그인 안 했으면 이 화면에서 바로 "카카오로 시작하고 참여하기" (처음이면 가입까지 한 번에).
 * 로그인하고 돌아오면(?join=1) 다시 누르지 않아도 바로 참여한다. 이미 로그인한 사람은 "참여하기" 를 한 번 누른다.
 */
export function JoinInvite({ token }: { token: string }) {
  const { status, startAsGuest } = useAuth();
  const router = useRouter();
  const autoJoin = useSearchParams().get("join") === "1";
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [startedAnonymous, setStartedAnonymous] = useState(false);
  const joining = useRef(false);

  async function join() {
    if (joining.current) return;
    joining.current = true;
    setBusy(true);
    setError(null);
    try {
      const joined = await api.post<{ collectionId: number }>(`/api/v1/invites/${encodeURIComponent(token)}/accept`);
      router.replace(`/shared/${joined.collectionId}`);
    } catch (e) {
      setError(errorMessage(e));
      setBusy(false);
      joining.current = false;
    }
  }

  // 이 화면에서 Apple 팝업으로 로그인했거나, 카카오에서 ?join=1 로 돌아왔으면 바로 참여
  useEffect(() => {
    if (status === "anonymous") setStartedAnonymous(true);
    if (status === "authenticated" && (autoJoin || startedAnonymous)) void join();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status, autoJoin, startedAnonymous]);

  if (status === "loading" || (status === "authenticated" && (autoJoin || startedAnonymous) && !error)) {
    return <div className="spinner" aria-label="참여하는 중" />;
  }
  if (status === "anonymous") {
    return (
      <>
        <SocialLoginButtons returnTo={`/i/${encodeURIComponent(token)}?join=1`} action="시작하고 참여하기" />
        <p className="faint" style={{ margin: 0 }}>토스터가 처음이면 로그인과 함께 가입되고 바로 참여해요.</p>
        <button className="btn btn-ghost" disabled={busy} onClick={() => {
          // 게스트가 되면 status 가 authenticated 로 바뀌고, 위 effect 가 바로 참여시킨다 (startedAnonymous)
          setBusy(true);
          startAsGuest().catch((e) => { setError(errorMessage(e)); setBusy(false); });
        }}>로그인 없이 참여하기</button>
        {error && <p style={{ color: "var(--danger)", margin: 0 }}>{error}</p>}
      </>
    );
  }
  return (
    <>
      <button className="btn btn-primary" style={{ height: 46 }} disabled={busy} onClick={() => void join()}>
        참여하기
      </button>
      {error && <p style={{ color: "var(--danger)", margin: 0 }}>{error}</p>}
    </>
  );
}
