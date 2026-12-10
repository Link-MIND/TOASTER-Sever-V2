"use client";

import { useQueryClient } from "@tanstack/react-query";
import { useParams, useRouter } from "next/navigation";
import { useEffect, useState, type FormEvent } from "react";
import { ConfirmDialog, PromptDialog } from "@/components/Dialog";
import { InvitePanel } from "@/components/InvitePanel";
import { MembersPanel, ROLE_LABEL } from "@/components/MembersPanel";
import { useNotice } from "@/components/Notice";
import { Reader, type ReadingTarget } from "@/components/Reader";
import { SharedItemCard } from "@/components/SharedItemCard";
import { api, ApiError } from "@/lib/api";
import Link from "next/link";
import { useAuth } from "@/lib/auth";
import { keys, useSharedCollection, useSharedItems } from "@/lib/queries";

/** 카운트다운이 흐르도록 1분마다 다시 그린다 */
function useNow(intervalMs: number) {
  const [now, setNow] = useState(() => Date.now());
  useEffect(() => {
    const id = setInterval(() => setNow(Date.now()), intervalMs);
    return () => clearInterval(id);
  }, [intervalMs]);
  return now;
}

export default function SharedCollectionPage() {
  const id = Number(useParams<{ id: string }>().id);
  const { me, isGuest } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const notice = useNotice();
  const now = useNow(60_000);
  const [burnt, setBurnt] = useState(false);
  const [reading, setReading] = useState<ReadingTarget | null>(null);
  const [renaming, setRenaming] = useState(false);
  const [confirm, setConfirm] = useState<"leave" | "delete" | null>(null);
  const detail = useSharedCollection(id);
  const items = useSharedItems(id, burnt);

  const refresh = () => queryClient.invalidateQueries({ queryKey: keys.sharedDetail(id) });

  if (detail.isError) {
    const gone = detail.error instanceof ApiError && detail.error.status === 404;
    return <div className="empty"><div className="icon">🥲</div>{gone ? "없거나 참여하지 않은 공용 컬렉션이에요." : "불러오지 못했어요."}</div>;
  }
  if (!detail.data || !me) return <div className="spinner" />;

  const d = detail.data;
  const canAdd = d.myRole !== "VIEWER";
  const isOwner = d.myRole === "OWNER";
  const list = items.data?.pages.flatMap((p) => p.items) ?? [];

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">🔥 {d.title}</h1>
          <div className="faint">{ROLE_LABEL[d.myRole]} · 멤버 {d.members.length}명</div>
        </div>
        <span className="spacer" />
        {isOwner && <button className="btn btn-sm" onClick={() => setRenaming(true)}>이름 바꾸기</button>}
        <button className="btn btn-sm" onClick={() => setConfirm("leave")}>나가기</button>
        {isOwner && <button className="btn btn-sm btn-danger" onClick={() => setConfirm("delete")}>삭제</button>}
      </div>

      <div className="shared-layout">
        <div>
          <div className="tabs">
            <button className={`tab${!burnt ? " on" : ""}`} onClick={() => setBurnt(false)}>🍞 토스트</button>
            <button className={`tab${burnt ? " on" : ""}`} onClick={() => setBurnt(true)}>🔥 탄 토스트</button>
          </div>
          {!burnt && canAdd && (isGuest ? <GuestNotice what="링크를 올리려면" /> : <AddItemForm collectionId={id} onSaved={refresh} />)}
          {burnt && (
            <p className="faint" style={{ marginTop: 0 }}>
              올라온 지 7일 동안 아무도 읽지 않은 토스트예요. 누군가 읽거나 다시 올리면 되살아나요.
            </p>
          )}
          {items.isPending && <div className="spinner" />}
          {items.isSuccess && list.length === 0 && (
            <div className="empty">
              <div className="icon">{burnt ? "✨" : "🍞"}</div>
              {burnt ? "탄 토스트가 없어요. 다들 부지런하네요!" : canAdd ? "첫 링크를 올려보세요." : "아직 올라온 링크가 없어요."}
            </div>
          )}
          <div className="list">
            {list.map((item) => (
              <SharedItemCard key={item.id} collectionId={id} item={item} now={now} myId={me.userId}
                canDelete={isOwner || item.addedBy?.userId === me.userId}
                onChanged={refresh} onRead={setReading} />
            ))}
          </div>
          {items.hasNextPage && (
            <div style={{ textAlign: "center", marginTop: 16 }}>
              <button className="btn" disabled={items.isFetchingNextPage} onClick={() => items.fetchNextPage()}>더 보기</button>
            </div>
          )}
        </div>
        <div className="stack">
          {isOwner && (isGuest ? <GuestNotice what="친구를 초대하려면" /> : <InvitePanel detail={d} onChanged={refresh} />)}
          <MembersPanel detail={d} myId={me.userId} onChanged={refresh} />
        </div>
      </div>

      <Reader target={reading} onClose={() => setReading(null)} />
      <PromptDialog open={renaming} title="공용 컬렉션 이름" initial={d.title} maxLength={30} onClose={() => setRenaming(false)}
        onSubmit={(title) => notice.run(async () => {
          await api.patch(`/api/v1/shared-collections/${id}/title`, { title });
          await Promise.all([refresh(), queryClient.invalidateQueries({ queryKey: keys.shared })]);
        })} />
      <ConfirmDialog open={confirm !== null}
        title={confirm === "delete" ? "공용 컬렉션을 지울까요?" : "공용 컬렉션에서 나갈까요?"}
        message={confirm === "delete" ? "모든 멤버가 더 이상 볼 수 없어요."
          : isOwner ? "방장 권한은 가장 먼저 참여한 멤버에게 넘어가요. 올린 링크는 남아요." : "올린 링크는 남아요."}
        confirmLabel={confirm === "delete" ? "지우기" : "나가기"} danger onClose={() => setConfirm(null)}
        onConfirm={() => notice.run(async () => {
          await api.delete(confirm === "delete" ? `/api/v1/shared-collections/${id}` : `/api/v1/shared-collections/${id}/members/me`);
          await queryClient.invalidateQueries({ queryKey: keys.shared });
          router.replace("/shared");
        })} />
    </>
  );
}

function AddItemForm({ collectionId, onSaved }: { collectionId: number; onSaved(): Promise<unknown> }) {
  const queryClient = useQueryClient();
  const notice = useNotice();
  const [url, setUrl] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(e: FormEvent) {
    e.preventDefault();
    const value = url.trim();
    if (!value) return;
    setBusy(true);
    const done = await notice.run(async () => {
      await api.post(`/api/v1/shared-collections/${collectionId}/items`, {
        url: /^https?:\/\//i.test(value) ? value : `https://${value}`,
      });
      await queryClient.invalidateQueries({ queryKey: keys.sharedItems(collectionId) });
      await onSaved();
      return true;
    }, "토스터에 올렸어요. 7일 안에 누가 읽어주길! 🍞");
    if (done) setUrl("");
    setBusy(false);
    setTimeout(() => void queryClient.invalidateQueries({ queryKey: keys.sharedItems(collectionId) }), 2500);
  }

  return (
    <form className="card add-form" onSubmit={submit}>
      <input className="input" placeholder="함께 볼 링크를 붙여넣고 Enter" value={url} onChange={(e) => setUrl(e.target.value)}
             inputMode="url" aria-label="공용 컬렉션에 올릴 링크" />
      <button className="btn btn-primary" disabled={busy || !url.trim()}>올리기</button>
    </form>
  );
}

/** 게스트는 공용 컬렉션에 참여·읽기만 된다 (서버가 SOCIAL_ACCOUNT_REQUIRED 로 막는다) */
function GuestNotice({ what }: { what: string }) {
  return (
    <div className="card" style={{ padding: "12px 14px", display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap", marginBottom: 12 }}>
      <span style={{ flex: 1, minWidth: 180 }}>{what} 카카오나 Apple 계정을 연결해 주세요. 게스트는 읽기만 할 수 있어요.</span>
      <Link className="btn btn-sm btn-primary" href="/me">계정 연결하기</Link>
    </div>
  );
}
