"use client";

import { useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { ConfirmDialog, Dialog, PromptDialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { openLink, type ReadingTarget } from "@/components/Reader";
import { Thumb } from "@/components/Thumb";
import { ApiError, api } from "@/lib/api";
import { useAuth } from "@/lib/auth";
import { keys, useSharedCollections } from "@/lib/queries";
import { hostOf, relativeTime } from "@/lib/time";
import type { Collection, ImportResult, Link } from "@/lib/types";

export function LinkCard(props: {
  link: Link;
  collections: Collection[];
  onChanged(): Promise<unknown>;
  onRead(target: ReadingTarget): void;
}) {
  const { link, collections } = props;
  const notice = useNotice();
  const [renaming, setRenaming] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [picking, setPicking] = useState(false);
  const image = link.preview?.imageUrl;
  const names = link.collectionIds
    .map((id) => collections.find((c) => c.id === id)?.title)
    .filter((t): t is string => Boolean(t));

  async function setRead(read: boolean) {
    await api.patch(`/api/v1/links/${link.id}/read-status`, { read });
    await props.onChanged();
  }

  async function open() {
    openLink({ url: link.url, title: link.title, frameable: link.preview?.frameable }, props.onRead);
    if (!link.read) await notice.run(() => setRead(true));
  }

  return (
    <article className="card link-card">
      <Thumb image={image} onClick={open}>
        {link.read && <span className="thumb-read">열람</span>}
      </Thumb>
      <div className="link-body">
        <div className="link-title" onClick={open} title={link.url}>{link.title}</div>
        <div className="link-meta">
          <span>{link.preview?.siteName ?? hostOf(link.url)}</span>
          <span>·</span>
          <span>{relativeTime(link.createdAt)}</span>
          {names.map((name) => <span key={name} className="chip">📁 {name}</span>)}
        </div>
        <div className="link-actions">
          <button className="btn btn-ghost btn-sm" onClick={() => notice.run(() => setRead(!link.read))}>
            {link.read ? "안 읽음으로" : "읽음으로"}
          </button>
          <button className="btn btn-ghost btn-sm" onClick={() => setPicking(true)}>컬렉션</button>
          <button className="btn btn-ghost btn-sm" onClick={() => setRenaming(true)}>이름</button>
          <button className="btn btn-ghost btn-sm btn-danger" onClick={() => setDeleting(true)}>삭제</button>
        </div>
      </div>

      <PromptDialog open={renaming} title="링크 이름 바꾸기" initial={link.title} maxLength={200}
        onClose={() => setRenaming(false)}
        onSubmit={(title) => notice.run(async () => {
          await api.patch(`/api/v1/links/${link.id}/title`, { title });
          await props.onChanged();
        })} />
      <ConfirmDialog open={deleting} title="이 링크를 지울까요?" message={link.title} confirmLabel="지우기" danger
        onClose={() => setDeleting(false)}
        onConfirm={() => notice.run(async () => {
          await api.delete(`/api/v1/links/${link.id}`);
          await props.onChanged();
        }, "링크를 지웠어요")} />
      <CollectionPicker open={picking} linkId={link.id} collections={collections} selected={link.collectionIds}
        onClose={() => setPicking(false)}
        onSave={(ids) => notice.run(async () => {
          await api.put(`/api/v1/links/${link.id}/collections`, { collectionIds: ids });
          await props.onChanged();
        })} />
    </article>
  );
}

function CollectionPicker(props: {
  open: boolean;
  linkId: number;
  collections: Collection[];
  selected: number[];
  onClose(): void;
  onSave(ids: number[]): Promise<unknown>;
}) {
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <PickerForm {...props} />
    </Dialog>
  );
}

function PickerForm(props: Parameters<typeof CollectionPicker>[0]) {
  const [ids, setIds] = useState(new Set(props.selected));
  const toggle = (id: number) =>
    setIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id); else next.add(id);
      return next;
    });
  return (
    <div className="dialog-body">
      <h2 className="dialog-title">어느 컬렉션에 담을까요?</h2>
      <div style={{ maxHeight: 320, overflowY: "auto" }}>
        {props.collections.length === 0 && <p className="faint">아직 컬렉션이 없어요. 왼쪽 ＋ 로 만들어보세요.</p>}
        {props.collections.map((c) => (
          <label key={c.id} className="check-row">
            <input type="checkbox" checked={ids.has(c.id)} onChange={() => toggle(c.id)} />
            📁 {c.title}
          </label>
        ))}
      </div>
      <SendToShared linkId={props.linkId} />
      <div className="dialog-actions">
        <button className="btn" onClick={props.onClose}>취소</button>
        <button className="btn btn-primary" disabled={ids.size > 20}
                onClick={async () => { await props.onSave([...ids]); props.onClose(); }}>
          저장 {ids.size > 0 && `(${ids.size})`}
        </button>
      </div>
    </div>
  );
}

type SendState = { kind: "sending" } | { kind: "done"; label: string } | { kind: "error"; message: string };

/**
 * 공용 컬렉션에 보내기. 내 컬렉션(체크 → 저장, 되돌릴 수 있음)과 달리 멤버 모두가 보게 되고 되돌릴 수 없어서
 * 체크박스가 아니라 줄마다 바로 보내는 버튼으로 둔다. 서버는 내 링크 넣기(import)를 링크 하나로 부른다.
 */
function SendToShared({ linkId }: { linkId: number }) {
  const { isGuest } = useAuth();
  const shared = useSharedCollections();
  const writable = (shared.data ?? []).filter((c) => c.myRole !== "VIEWER");
  const [states, setStates] = useState<Record<number, SendState>>({});
  const queryClient = useQueryClient();

  if (!isGuest && writable.length === 0) return null;   // 보낼 곳이 없으면 구역을 숨긴다

  async function send(collectionId: number) {
    setStates((prev) => ({ ...prev, [collectionId]: { kind: "sending" } }));
    let next: SendState;
    try {
      const result = await api.post<ImportResult>(`/api/v1/shared-collections/${collectionId}/items/import`, { linkIds: [linkId] });
      next = { kind: "done", label: result.added > 0 ? "✓ 보냄" : result.rekindled > 0 ? "✓ 다시 구움" : "이미 있어요" };
      await queryClient.invalidateQueries({ queryKey: keys.sharedItems(collectionId) });
    } catch (e) {
      const message = e instanceof ApiError && e.code === "IMPORT_LIMIT_EXCEEDED"
        ? "이번 한 시간에 보낼 수 있는 링크를 다 썼어요. 잠시 뒤 다시 해 주세요."
        : e instanceof Error ? e.message : "보내지 못했어요.";
      next = { kind: "error", message };
    }
    setStates((prev) => ({ ...prev, [collectionId]: next }));
  }

  return (
    <section style={{ borderTop: "1px solid var(--border)", paddingTop: 12, display: "flex", flexDirection: "column", gap: 4 }}>
      <div>
        <strong style={{ fontSize: 14 }}>공용 컬렉션에 보내기</strong>
        <span className="faint" style={{ fontSize: 12.5 }}> · 멤버 모두가 보게 돼요</span>
      </div>
      {isGuest ? (
        <p className="faint" style={{ margin: 0, fontSize: 13 }}>마이페이지에서 카카오나 Apple 계정을 연결하면 보낼 수 있어요.</p>
      ) : (
        <div style={{ maxHeight: 200, overflowY: "auto" }}>
          {writable.map((c) => {
            const state = states[c.id];
            return (
              <div key={c.id}>
              <div className="check-row" style={{ cursor: "default" }}>
                <span style={{ flex: 1, minWidth: 0, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                  👥 {c.title} <span className="faint">({c.memberCount}명)</span>
                </span>
                {state?.kind === "done" ? (
                  <span className="faint" style={{ fontSize: 13 }}>{state.label}</span>
                ) : (
                  <button type="button" className="btn btn-sm" disabled={state?.kind === "sending"} onClick={() => void send(c.id)}>
                    {state?.kind === "sending" ? "보내는 중" : "보내기"}
                  </button>
                )}
              </div>
              {state?.kind === "error" && <p style={{ margin: "0 10px 6px", color: "var(--danger)", fontSize: 13 }}>{state.message}</p>}
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}
