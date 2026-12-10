"use client";

import { useState } from "react";
import { ConfirmDialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { api } from "@/lib/api";
import type { Member, MemberRole, SharedCollectionDetail } from "@/lib/types";

const ROLE_LABEL: Record<MemberRole, string> = { OWNER: "방장", EDITOR: "굽는 사람", VIEWER: "구경꾼" };

export function MembersPanel(props: { detail: SharedCollectionDetail; myId: number; onChanged(): Promise<unknown> }) {
  const notice = useNotice();
  const [kicking, setKicking] = useState<Member | null>(null);
  const isOwner = props.detail.myRole === "OWNER";
  return (
    <section className="card panel">
      <h3>멤버 {props.detail.members.length}명</h3>
      {props.detail.members.map((m) => (
        <div key={m.userId} className="member">
          <div className="avatar">{(m.nickname ?? "?").slice(0, 1)}</div>
          <div style={{ minWidth: 0 }}>
            <div>{m.nickname ?? "알 수 없음"}{m.userId === props.myId && <span className="faint"> (나)</span>}</div>
            <div className="faint">{ROLE_LABEL[m.role]}</div>
          </div>
          <span className="spacer" />
          {isOwner && m.role !== "OWNER" && (
            <button className="btn btn-ghost btn-sm btn-danger" onClick={() => setKicking(m)}>내보내기</button>
          )}
        </div>
      ))}
      <ConfirmDialog open={kicking !== null} title={`${kicking?.nickname ?? "이 멤버"}님을 내보낼까요?`}
        message="올린 링크는 그대로 남아요." confirmLabel="내보내기" danger onClose={() => setKicking(null)}
        onConfirm={() => notice.run(async () => {
          await api.delete(`/api/v1/shared-collections/${props.detail.id}/members/${kicking!.userId}`);
          await props.onChanged();
        })} />
    </section>
  );
}

export { ROLE_LABEL };
