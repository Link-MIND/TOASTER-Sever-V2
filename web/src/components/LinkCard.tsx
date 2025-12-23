"use client";

import { useState } from "react";
import { ConfirmDialog, Dialog, PromptDialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { openLink, type ReadingTarget } from "@/components/Reader";
import { api } from "@/lib/api";
import { hostOf, relativeTime } from "@/lib/time";
import type { Collection, Link } from "@/lib/types";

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
      <div className="thumb" style={image ? { backgroundImage: `url("${image}")` } : undefined} onClick={open}>
        {!image && "🍞"}
        {link.read && <span className="thumb-read">열람</span>}
      </div>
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
      <CollectionPicker open={picking} collections={collections} selected={link.collectionIds}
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
