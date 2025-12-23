"use client";

import { useState } from "react";
import { ConfirmDialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { openLink, type ReadingTarget } from "@/components/Reader";
import { api } from "@/lib/api";
import { burnState, hostOf, relativeTime } from "@/lib/time";
import type { SharedItem } from "@/lib/types";

export function SharedItemCard(props: {
  collectionId: number;
  item: SharedItem;
  now: number;
  canDelete: boolean;
  onChanged(): Promise<unknown>;
  onRead(target: ReadingTarget): void;
}) {
  const { item } = props;
  const notice = useNotice();
  const [deleting, setDeleting] = useState(false);
  const state = burnState(item, props.now);
  const burnt = state.kind === "burnt";
  const image = item.preview?.imageUrl;

  async function open() {
    openLink({ url: item.url, title: item.title, frameable: item.preview?.frameable }, props.onRead);
    if (!item.readByMe) {
      await notice.run(async () => {
        await api.post(`/api/v1/shared-collections/${props.collectionId}/items/${item.id}/read`);
        await props.onChanged();
      });
    }
  }

  return (
    <article className={`card link-card${burnt ? " burnt" : ""}`}>
      <div className="thumb" style={image ? { backgroundImage: `url("${image}")` } : undefined} onClick={open}>
        {!image && (burnt ? "🔥" : "🍞")}
        {item.readByMe && !burnt && <span className="thumb-read">열람</span>}
      </div>
      <div className="link-body">
        <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
          <BurnBadge state={state} />
          {item.readCount > 0 && <span className="faint">👀 {item.readCount}명이 읽었어요</span>}
        </div>
        <div className="link-title" onClick={open} title={item.url}>{item.title}</div>
        <div className="link-meta">
          <span>{item.preview?.siteName ?? hostOf(item.url)}</span>
          <span>·</span>
          <span>{item.addedBy?.nickname ?? "알 수 없음"} · {relativeTime(item.addedAt)}</span>
        </div>
        <div className="link-actions">
          {burnt && <button className="btn btn-sm" onClick={open}>읽고 되살리기</button>}
          <button className="btn btn-ghost btn-sm" onClick={() => notice.run(
            () => api.post("/api/v1/links", { url: item.url }), "내 링크에 저장했어요")}>
            내 링크에 저장
          </button>
          {props.canDelete && (
            <button className="btn btn-ghost btn-sm btn-danger" onClick={() => setDeleting(true)}>삭제</button>
          )}
        </div>
      </div>
      <ConfirmDialog open={deleting} title="공용 컬렉션에서 지울까요?" message={item.title} confirmLabel="지우기" danger
        onClose={() => setDeleting(false)}
        onConfirm={() => notice.run(async () => {
          await api.delete(`/api/v1/shared-collections/${props.collectionId}/items/${item.id}`);
          await props.onChanged();
        })} />
    </article>
  );
}

function BurnBadge({ state }: { state: ReturnType<typeof burnState> }) {
  switch (state.kind) {
    case "saved":
      return <span className="badge badge-butter">🍞 지켜진 토스트</span>;
    case "burnt":
      return <span className="badge badge-char">🔥 탔어요</span>;
    case "toasting":
      return <span className={`badge ${state.soon ? "badge-hot" : ""}`}>⏳ {state.label}</span>;
  }
}
