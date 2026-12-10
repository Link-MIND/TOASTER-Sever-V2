"use client";

import { useState } from "react";
import { useNotice } from "@/components/Notice";
import { api } from "@/lib/api";
import { KAKAO_JS_KEY, shareToKakao, xShareUrl } from "@/lib/social";
import { expiryLabel } from "@/lib/time";
import type { Invite, MemberRole, SharedCollectionDetail } from "@/lib/types";

const KINDS: { role: Exclude<MemberRole, "OWNER">; title: string; hint: string }[] = [
  { role: "EDITOR", title: "함께 굽기 초대", hint: "링크를 올릴 수 있어요 · 카카오톡처럼 아는 사람에게" },
  { role: "VIEWER", title: "구경하기 초대", hint: "보기만 할 수 있어요 · X 처럼 공개된 곳에" },
];

export function InvitePanel({ detail, onChanged }: { detail: SharedCollectionDetail; onChanged(): Promise<unknown> }) {
  return (
    <section className="card panel">
      <h3>초대 링크</h3>
      {KINDS.map((kind) => (
        <InviteRow key={kind.role} {...kind} detail={detail}
                   invite={detail.invites.find((i) => i.role === kind.role)} onChanged={onChanged} />
      ))}
    </section>
  );
}

function InviteRow(props: {
  role: Exclude<MemberRole, "OWNER">; title: string; hint: string;
  detail: SharedCollectionDetail; invite: Invite | undefined; onChanged(): Promise<unknown>;
}) {
  const notice = useNotice();
  const [busy, setBusy] = useState(false);
  const base = `/api/v1/shared-collections/${props.detail.id}/invites`;
  const text = `🍞 '${props.detail.title}' 공용 컬렉션에 초대할게요! 7일 안에 아무도 안 읽으면 토스트가 타버려요.`;

  async function issue() {
    setBusy(true);
    await notice.run(async () => {
      await api.post(base, { role: props.role });
      await props.onChanged();
    }, props.invite ? "새 링크를 만들었어요. 이전 링크는 더 이상 쓸 수 없어요." : "초대 링크를 만들었어요");
    setBusy(false);
  }

  return (
    <div className="stack" style={{ gap: 8 }}>
      <div>
        <strong>{props.title}</strong>
        <div className="faint">{props.hint}</div>
      </div>
      {props.invite ? (
        <>
          <div className="invite-url">{props.invite.url}</div>
          <div className="faint">{expiryLabel(props.invite.expiresAt)} · 계속 초대하려면 재발급하세요</div>
          <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
            <button className="btn btn-sm" onClick={() => notice.run(
              () => navigator.clipboard.writeText(props.invite!.url), "링크를 복사했어요")}>복사</button>
            {KAKAO_JS_KEY && (
              <button className="btn btn-sm btn-kakao" style={{ height: 30 }} onClick={() => notice.run(() => shareToKakao({
                title: `'${props.detail.title}' 공용 컬렉션`,
                description: "함께 링크를 모으고, 타기 전에 읽어주세요 🍞",
                url: props.invite!.url,
                imageUrl: new URL("/og.png", window.location.origin).toString(),
              }))}>카카오톡</button>
            )}
            <a className="btn btn-sm" href={xShareUrl(text, props.invite.url)} target="_blank" rel="noopener noreferrer">X에 공유</a>
            <span className="spacer" />
            <button className="btn btn-ghost btn-sm" disabled={busy} onClick={issue}>재발급</button>
            <button className="btn btn-ghost btn-sm btn-danger" onClick={() => notice.run(async () => {
              await api.delete(`${base}/${props.invite!.id}`);
              await props.onChanged();
            }, "초대 링크를 껐어요")}>끄기</button>
          </div>
        </>
      ) : (
        <button className="btn btn-sm" disabled={busy} onClick={issue}>링크 만들기</button>
      )}
    </div>
  );
}
