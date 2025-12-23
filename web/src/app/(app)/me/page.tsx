"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { ConfirmDialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { useAuth } from "@/lib/auth";

export default function MePage() {
  const { me, signOut, withdraw } = useAuth();
  const router = useRouter();
  const notice = useNotice();
  const [confirm, setConfirm] = useState(false);
  if (!me) return null;
  return (
    <>
      <div className="page-head">
        <h1 className="page-title">마이페이지</h1>
      </div>
      <section className="card panel" style={{ maxWidth: 520 }}>
        <div className="member">
          <div className="avatar" style={{ width: 48, height: 48, fontSize: 20 }}>{me.nickname.slice(0, 1)}</div>
          <div>
            <strong style={{ fontSize: 17 }}>{me.nickname}</strong>
            <div className="faint">{me.providers.map((p) => (p === "KAKAO" ? "카카오" : "Apple")).join(" · ")} 계정</div>
          </div>
        </div>
        <div className="row" style={{ marginTop: 8 }}>
          <button className="btn" onClick={async () => { await signOut(); router.replace("/login"); }}>로그아웃</button>
          <span className="spacer" />
          <button className="btn btn-ghost btn-danger" onClick={() => setConfirm(true)}>회원 탈퇴</button>
        </div>
      </section>
      <ConfirmDialog open={confirm} title="정말 탈퇴할까요?" danger confirmLabel="탈퇴하기" onClose={() => setConfirm(false)}
        message="저장한 링크와 컬렉션이 모두 지워지고 되돌릴 수 없어요. 방장인 공용 컬렉션은 가장 오래된 멤버에게 넘어가요."
        onConfirm={() => notice.run(async () => { await withdraw(); router.replace("/login"); })} />
    </>
  );
}
