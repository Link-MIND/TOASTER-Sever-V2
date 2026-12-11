"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState } from "react";
import { ConfirmDialog } from "@/components/Dialog";
import { ProfileAvatar } from "@/components/ProfileAvatar";
import { ProfileEditDialog } from "@/components/ProfileEditDialog";
import { useNotice } from "@/components/Notice";
import { useAuth } from "@/lib/auth";
import { APPLE_SERVICES_ID, KAKAO_REST_API_KEY, appleIdToken, kakaoLogoutUrl, startKakaoLogin } from "@/lib/social";

export default function MePage() {
  return (
    <Suspense>
      <Me />
    </Suspense>
  );
}

function Me() {
  const { me, isGuest, signOut, withdraw, linkApple, changeNickname, changeAvatar } = useAuth();
  const router = useRouter();
  const notice = useNotice();
  const linked = useSearchParams().get("linked");
  const [confirm, setConfirm] = useState(false);
  const [confirmGuestSignOut, setConfirmGuestSignOut] = useState(false);
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    if (linked) {
      notice.notify(`${linked === "APPLE" ? "Apple" : "카카오"} 계정을 연결했어요. 이제 다른 기기에서도 로그인할 수 있어요.`);
      router.replace("/me");
    }
  }, [linked, notice, router]);

  if (!me) return null;

  async function logout() {
    await signOut();
    // 카카오 계정이면 브라우저의 카카오 로그인도 끊는다 (다음 로그인 때 계정을 다시 고를 수 있게)
    const kakaoLogout = me!.providers.includes("KAKAO") ? kakaoLogoutUrl() : null;
    if (kakaoLogout) window.location.assign(kakaoLogout);
    else router.replace("/login");
  }

  return (
    <>
      <div className="page-head">
        <h1 className="page-title">마이페이지</h1>
      </div>
      {isGuest && (
        <section className="card panel" style={{ maxWidth: 520, marginBottom: 16 }}>
          <strong>게스트로 쓰는 중이에요</strong>
          <p className="muted" style={{ margin: 0 }}>
            지금은 이 브라우저에서만 들어올 수 있어요. 로그아웃하거나 브라우저 데이터를 지우면 다시 들어올 수 없고, 저장한 링크도 사라져요.
            계정을 연결하면 지금까지 저장한 그대로 다른 기기에서도 쓸 수 있어요.
          </p>
          <div className="row" style={{ marginTop: 8, flexWrap: "wrap" }}>
            {KAKAO_REST_API_KEY && <button className="btn btn-kakao" onClick={() => startKakaoLogin("link")}>카카오 계정 연결하기</button>}
            {APPLE_SERVICES_ID && (
              <button className="btn btn-apple" onClick={() => notice.run(async () => {
                await linkApple(await appleIdToken());
              }, "Apple 계정을 연결했어요.")}> Apple 계정 연결하기</button>
            )}
          </div>
        </section>
      )}
      <section className="card panel" style={{ maxWidth: 520 }}>
        <div className="member">
          <ProfileAvatar nickname={me.nickname} imageUrl={me.profileImageUrl} size={48} />
          <div style={{ flex: 1, minWidth: 0 }}>
            <strong style={{ fontSize: 17 }}>{me.nickname}</strong>
            <div className="faint">
              {isGuest ? "게스트" : `${me.providers.map((p) => (p === "KAKAO" ? "카카오" : "Apple")).join(" · ")} 계정`}
            </div>
          </div>
          <button className="btn btn-ghost" onClick={() => setEditing(true)}>프로필 수정</button>
        </div>
        <div className="row" style={{ marginTop: 8 }}>
          <button className="btn" onClick={() => (isGuest ? setConfirmGuestSignOut(true) : void logout())}>로그아웃</button>
          <span className="spacer" />
          <button className="btn btn-ghost btn-danger" onClick={() => setConfirm(true)}>회원 탈퇴</button>
        </div>
      </section>
      <ProfileEditDialog open={editing} me={me} onClose={() => setEditing(false)}
        onSave={async (nickname, avatar) => {
          const saved = await notice.run(async () => {
            if (nickname !== null) await changeNickname(nickname);
            if (avatar !== undefined) await changeAvatar(avatar);
            return true;
          }, "프로필을 바꿨어요.");
          if (!saved) throw new Error("not saved");   // 대화상자를 닫지 않는다
        }} />
      <ConfirmDialog open={confirmGuestSignOut} title="게스트로 로그아웃할까요?" danger confirmLabel="로그아웃"
        onClose={() => setConfirmGuestSignOut(false)}
        message="게스트는 로그아웃하면 다시 들어올 수 없어요. 저장한 링크와 컬렉션도 하루 뒤 지워져요. 남기려면 먼저 계정을 연결하세요."
        onConfirm={() => notice.run(logout)} />
      <ConfirmDialog open={confirm} title="정말 탈퇴할까요?" danger confirmLabel="탈퇴하기" onClose={() => setConfirm(false)}
        message="저장한 링크와 컬렉션이 모두 지워지고 되돌릴 수 없어요. 방장인 공용 컬렉션은 가장 오래된 멤버에게 넘어가요."
        onConfirm={() => notice.run(async () => { await withdraw(); router.replace("/login"); })} />
    </>
  );
}
