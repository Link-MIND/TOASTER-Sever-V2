"use client";

import { useQueryClient } from "@tanstack/react-query";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState, type FormEvent } from "react";
import { ImportToSharedDialog } from "@/components/ImportToSharedDialog";
import { LinkCard } from "@/components/LinkCard";
import { useNotice } from "@/components/Notice";
import { Reader, type ReadingTarget } from "@/components/Reader";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth";
import { keys, useCollections, useLinks, useWeeklyStats, type LinkScope, type ReadFilter } from "@/lib/queries";

export default function LinksPage() {
  return (
    <Suspense>
      <Links />
    </Suspense>
  );
}

function parseScope(c: string | null): LinkScope {
  if (c === "unassigned") return { kind: "unassigned" };
  const id = Number(c);
  return c && Number.isInteger(id) ? { kind: "collection", id } : { kind: "all" };
}

function Links() {
  const params = useSearchParams();
  const router = useRouter();
  const scope = parseScope(params.get("c"));
  const read = (["unread", "read"].includes(params.get("read") ?? "") ? params.get("read") : "all") as ReadFilter;
  const collections = useCollections("MANUAL");
  const links = useLinks(scope, read);
  const queryClient = useQueryClient();
  const [reading, setReading] = useState<ReadingTarget | null>(null);
  const [importing, setImporting] = useState(false);
  const collectionId = scope.kind === "collection" ? scope.id : null;

  // "최근 열어본 순" 정렬을 위해 컬렉션을 열었다고 알린다
  useEffect(() => {
    if (collectionId === null) return;
    api.post(`/api/v1/collections/${collectionId}/open`)
      .then(() => queryClient.invalidateQueries({ queryKey: keys.collections }))
      .catch(() => undefined);
  }, [collectionId, queryClient]);

  const refresh = () => Promise.all([
    queryClient.invalidateQueries({ queryKey: keys.links }),
    queryClient.invalidateQueries({ queryKey: keys.counts }),
  ]);

  const title = scope.kind === "all" ? "전체 링크"
    : scope.kind === "unassigned" ? "미분류"
    : collections.data?.find((c) => c.id === scope.id)?.title ?? "컬렉션";

  function setRead(next: ReadFilter) {
    const q = new URLSearchParams(params);
    if (next === "all") q.delete("read"); else q.set("read", next);
    router.replace(`/links?${q}`);
  }

  const items = links.data?.pages.flatMap((p) => p.items) ?? [];

  return (
    <>
      <div className="page-head">
        <h1 className="page-title">{title}</h1>
        <span className="spacer" />
        {collectionId !== null && items.length > 0 && (
          <button className="btn" onClick={() => setImporting(true)}>공용 컬렉션에 넣기</button>
        )}
        <span className="seg">
          {(["all", "unread", "read"] as const).map((r) => (
            <button key={r} className={read === r ? "on" : ""} onClick={() => setRead(r)}>
              {r === "all" ? "전체" : r === "unread" ? "안 읽음" : "읽음"}
            </button>
          ))}
        </span>
      </div>

      {scope.kind === "all" && <WeeklyStatsCard />}
      <AddLinkForm collectionId={collectionId} onSaved={refresh} />

      {links.isPending && <div className="spinner" />}
      {links.isError && <p className="muted">링크를 불러오지 못했어요.</p>}
      {links.isSuccess && items.length === 0 && (
        <div className="empty">
          <div className="icon">🍞</div>
          {read === "unread" ? "안 읽은 링크가 없어요. 다 구웠네요!" : "아직 저장한 링크가 없어요. 위에 링크를 붙여넣어 보세요."}
        </div>
      )}
      <div className="list">
        {items.map((link) => (
          <LinkCard key={link.id} link={link} collections={collections.data ?? []} onChanged={refresh} onRead={setReading} />
        ))}
      </div>
      {links.hasNextPage && (
        <div style={{ textAlign: "center", marginTop: 16 }}>
          <button className="btn" disabled={links.isFetchingNextPage} onClick={() => links.fetchNextPage()}>더 보기</button>
        </div>
      )}
      <Reader target={reading} onClose={() => setReading(null)} />
      {collectionId !== null && (
        <ImportToSharedDialog open={importing} collectionId={collectionId} collectionTitle={title} onClose={() => setImporting(false)} />
      )}
    </>
  );
}

/**
 * 이번 주 열람 현황. iOS 홈 상단 카드와 같은 모양(닉네임, "잊지 않고 읽었어요", 주색 진행 바).
 * 링크를 저장하거나 읽으면 keys.links 무효화로 함께 갱신된다.
 */
function WeeklyStatsCard() {
  const stats = useWeeklyStats();
  const { me } = useAuth();
  if (!stats.data) return null;
  const { saved, read } = stats.data;
  const percent = saved === 0 ? 0 : Math.min(100, Math.round((read / saved) * 100));
  return (
    <section className="card weekly" aria-label="이번 주 열람 현황">
      <div className="weekly-head">
        <p className="weekly-text">
          {me && <strong>{me.nickname}님<br /></strong>}
          이번 주 토스터로 <strong className="weekly-accent">{read}개</strong>의 링크를<br />잊지 않고 읽었어요!
        </p>
        <span className="weekly-count">{read} / {saved}</span>
      </div>
      <div className="weekly-bar" role="progressbar" aria-valuemin={0} aria-valuemax={saved} aria-valuenow={read}
           aria-label={`이번 주 저장 ${saved}개 중 ${read}개 읽음`}>
        <span style={{ width: `${percent}%` }} />
      </div>
    </section>
  );
}

function AddLinkForm({ collectionId, onSaved }: { collectionId: number | null; onSaved(): Promise<unknown> }) {
  const [url, setUrl] = useState("");
  const [busy, setBusy] = useState(false);
  const notice = useNotice();

  async function submit(e: FormEvent) {
    e.preventDefault();
    const value = url.trim();
    if (!value) return;
    setBusy(true);
    const saved = await notice.run(async () => {
      await api.post("/api/v1/links", {
        url: /^https?:\/\//i.test(value) ? value : `https://${value}`,
        collectionIds: collectionId ? [collectionId] : [],
      });
      await onSaved();
      return true;
    }, "토스터에 넣었어요 🍞");
    if (saved) setUrl("");
    setBusy(false);
    // 미리보기(OG)는 서버가 비동기로 가져오므로 잠시 뒤 한 번 더 갱신한다
    setTimeout(() => void onSaved(), 2500);
  }

  return (
    <form className="card add-form" onSubmit={submit}>
      <input className="input" placeholder="링크를 붙여넣고 Enter" value={url} onChange={(e) => setUrl(e.target.value)}
             inputMode="url" aria-label="저장할 링크" />
      <button className="btn btn-primary" disabled={busy || !url.trim()}>저장</button>
    </form>
  );
}
