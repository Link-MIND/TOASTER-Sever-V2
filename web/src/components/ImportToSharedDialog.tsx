"use client";

import { useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { Dialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { ApiError, api } from "@/lib/api";
import { useAuth } from "@/lib/auth";
import { keys, useSharedCollections } from "@/lib/queries";
import { MAX_IMPORT_LINKS, type ImportResult, type Link, type LinkPage } from "@/lib/types";

/** 컬렉션 하나에서 가져올 최대 링크 수 (고르는 화면용) */
const MAX_LIST = 300;

/** 개인 컬렉션의 링크를 공용 컬렉션에 복사해 넣기. 개인 링크는 그대로 남는다 */
export function ImportToSharedDialog(props: { open: boolean; collectionId: number; collectionTitle: string; onClose(): void }) {
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <ImportForm {...props} />
    </Dialog>
  );
}

type Target = { kind: "existing"; id: number } | { kind: "new" };

function ImportForm({ collectionId, collectionTitle, onClose }: Parameters<typeof ImportToSharedDialog>[0]) {
  const { isGuest } = useAuth();
  const shared = useSharedCollections();
  const writable = (shared.data ?? []).filter((c) => c.myRole !== "VIEWER");
  const [target, setTarget] = useState<Target | null>(null);
  const [links, setLinks] = useState<Link[] | null>(null);
  const [selected, setSelected] = useState<Set<number>>(new Set());
  const [limit, setLimit] = useState(MAX_IMPORT_LINKS);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const queryClient = useQueryClient();
  const notice = useNotice();
  const router = useRouter();

  // 컬렉션의 링크를 모두(최대 MAX_LIST) 불러와 앞에서부터 한도만큼 골라 둔다
  useEffect(() => {
    let cancelled = false;
    (async () => {
      const all: Link[] = [];
      let cursor: number | null = null;
      do {
        const params = new URLSearchParams({ size: "100", collectionId: String(collectionId) });
        if (cursor) params.set("cursor", String(cursor));
        const page: LinkPage = await api.get<LinkPage>(`/api/v1/links?${params}`);
        all.push(...page.items);
        cursor = page.nextCursor;
      } while (cursor && all.length < MAX_LIST);
      if (cancelled) return;
      setLinks(all);
      setSelected(new Set(all.slice(0, MAX_IMPORT_LINKS).map((l) => l.id)));
    })().catch(() => !cancelled && setLinks([]));
    return () => {
      cancelled = true;
    };
  }, [collectionId]);

  function toggle(id: number) {
    setSelected((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else if (next.size < limit) next.add(id);
      return next;
    });
  }

  async function submit() {
    if (!target || selected.size === 0) return;
    setBusy(true);
    setError(null);
    let sharedId = target.kind === "existing" ? target.id : null;
    try {
      if (sharedId === null) {
        sharedId = (await api.post<{ id: number }>("/api/v1/shared-collections", { title: collectionTitle })).id;
        // 넣기가 실패해도 다시 만들지 않게 방금 만든 곳을 고른 상태로
        setTarget({ kind: "existing", id: sharedId });
        await queryClient.invalidateQueries({ queryKey: keys.shared });
      }
      const ids = (links ?? []).filter((l) => selected.has(l.id)).map((l) => l.id);
      const result = await api.post<ImportResult>(`/api/v1/shared-collections/${sharedId}/items/import`, { linkIds: ids });
      await queryClient.invalidateQueries({ queryKey: keys.sharedItems(sharedId) });
      const already = result.unchanged + result.rekindled;
      notice.notify(`${result.added}개를 넣었어요${already > 0 ? ` (이미 있던 ${already}개는 그대로)` : ""}.`);
      onClose();
      router.push(`/shared/${sharedId}`);
    } catch (e) {
      if (e instanceof ApiError && e.code === "IMPORT_LIMIT_EXCEEDED") {
        const remaining = Number(e.problem.remaining ?? 0);
        setLimit(remaining);
        setSelected((prev) => new Set([...prev].slice(0, remaining)));
        setError(remaining > 0
          ? `지금은 ${remaining}개까지 넣을 수 있어요. 고른 링크를 줄였으니 다시 눌러 주세요.`
          : "이번 한 시간에 넣을 수 있는 링크를 다 썼어요. 잠시 뒤 다시 해 주세요.");
      } else {
        setError(e instanceof Error ? e.message : "문제가 생겼어요. 잠시 뒤 다시 시도해주세요.");
      }
    } finally {
      setBusy(false);
    }
  }

  if (isGuest) {
    return (
      <div className="dialog-body">
        <h2 className="dialog-title">공용 컬렉션에 넣기</h2>
        <p className="muted" style={{ margin: 0 }}>로그인 없이 시작한 계정은 공용 컬렉션에 링크를 넣을 수 없어요. 마이페이지에서 카카오나 Apple 계정을 연결해 주세요.</p>
        <div className="dialog-actions"><button className="btn" onClick={onClose}>닫기</button></div>
      </div>
    );
  }

  return (
    <div className="dialog-body">
      <h2 className="dialog-title">공용 컬렉션에 넣기</h2>
      <p className="faint" style={{ margin: 0 }}>“{collectionTitle}”의 링크를 복사해 넣어요. 내 컬렉션은 그대로 남아요.</p>

      <div style={{ display: "flex", flexDirection: "column", gap: 2 }} role="radiogroup" aria-label="넣을 공용 컬렉션">
        {writable.map((c) => (
          <label key={c.id} className="check-row">
            <input type="radio" name="import-target" checked={target?.kind === "existing" && target.id === c.id}
              onChange={() => setTarget({ kind: "existing", id: c.id })} />
            <span>{c.title}</span><span className="faint">멤버 {c.memberCount}명</span>
          </label>
        ))}
        <label className="check-row">
          <input type="radio" name="import-target" checked={target?.kind === "new"} onChange={() => setTarget({ kind: "new" })} />
          <span>+ 새 공용 컬렉션 “{collectionTitle}”</span>
        </label>
      </div>

      {links === null && <div className="spinner" />}
      {links?.length === 0 && <p className="muted" style={{ margin: 0 }}>이 컬렉션에 넣을 링크가 없어요.</p>}
      {links && links.length > 0 && (
        <>
          <div className="row" style={{ alignItems: "baseline" }}>
            <strong style={{ fontSize: 14 }}>넣을 링크</strong>
            <span className="faint" style={{ fontSize: 12.5 }}>{selected.size}/{limit}개 · 한 시간에 {MAX_IMPORT_LINKS}개까지</span>
            <span className="spacer" />
            <button type="button" className="btn btn-ghost" onClick={() => setSelected(new Set())}>모두 해제</button>
          </div>
          <div style={{ maxHeight: 260, overflowY: "auto", display: "flex", flexDirection: "column", gap: 2 }}>
            {links.map((l) => (
              <label key={l.id} className="check-row">
                <input type="checkbox" checked={selected.has(l.id)} disabled={!selected.has(l.id) && selected.size >= limit}
                  onChange={() => toggle(l.id)} />
                <span style={{ overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>{l.title}</span>
              </label>
            ))}
          </div>
        </>
      )}

      <p className="faint" style={{ margin: 0, fontSize: 12.5 }}>
        공용 컬렉션 멤버 모두가 이 링크를 보게 돼요. 넣은 뒤 7일 안에 나 말고 아무도 읽지 않으면 토스트가 타요.
      </p>
      {error && <p style={{ margin: 0, color: "var(--danger)", fontSize: 13.5 }}>{error}</p>}
      <div className="dialog-actions">
        <button type="button" className="btn" onClick={onClose}>취소</button>
        <button className="btn btn-primary" disabled={busy || !target || selected.size === 0} onClick={() => void submit()}>
          {selected.size}개 넣기
        </button>
      </div>
    </div>
  );
}
