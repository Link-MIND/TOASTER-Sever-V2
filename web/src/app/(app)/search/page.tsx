"use client";

import { useQueryClient } from "@tanstack/react-query";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState } from "react";
import { LinkCard } from "@/components/LinkCard";
import { Reader, type ReadingTarget } from "@/components/Reader";
import { keys, useCollectionSearch, useCollections, useLinkSearch } from "@/lib/queries";

export default function SearchPage() {
  return (
    <Suspense>
      <Search />
    </Suspense>
  );
}

const MAX_LENGTH = 100;
const COLLECTION_TITLE_MAX = 30;

function Search() {
  const params = useSearchParams();
  const router = useRouter();
  const q = (params.get("q") ?? "").trim().slice(0, MAX_LENGTH);
  const [input, setInput] = useState(q);
  const [reading, setReading] = useState<ReadingTarget | null>(null);
  const queryClient = useQueryClient();
  const collections = useCollections("MANUAL");
  // 컬렉션 제목은 30자까지라 그보다 긴 검색어는 컬렉션을 찾지 않는다
  const searchCollections = q.length <= COLLECTION_TITLE_MAX;
  const matchedCollections = useCollectionSearch(searchCollections ? q : "");
  const links = useLinkSearch(q);

  // 사이드바 검색창에서 다시 검색하면 URL 만 바뀌므로 입력칸도 맞춘다
  useEffect(() => setInput(q), [q]);

  // 타이핑이 멈추면 URL 로 반영 (주소를 공유하거나 뒤로 가기로 돌아올 수 있게)
  useEffect(() => {
    const next = input.trim();
    if (next === q) return;
    const timer = setTimeout(() => {
      router.replace(next ? `/search?${new URLSearchParams({ q: next })}` : "/search");
    }, 250);
    return () => clearTimeout(timer);
  }, [input, q, router]);

  const refresh = () => Promise.all([
    queryClient.invalidateQueries({ queryKey: keys.links }),
    queryClient.invalidateQueries({ queryKey: keys.counts }),
  ]);

  const items = links.data?.pages.flatMap((p) => p.items) ?? [];
  const found = searchCollections ? matchedCollections.data ?? [] : [];
  const settled = links.isSuccess && (!searchCollections || matchedCollections.isSuccess);

  return (
    <>
      <div className="page-head">
        <h1 className="page-title">검색</h1>
      </div>

      <div className="card add-form">
        <input className="input" id="search-page-input" type="search" autoFocus value={input} maxLength={MAX_LENGTH}
               placeholder="제목, 사이트 주소, 컬렉션 이름" aria-label="검색어"
               onChange={(e) => setInput(e.target.value)} />
      </div>

      {!q && <div className="empty"><div className="icon">🔎</div>저장한 링크와 컬렉션을 찾아보세요.</div>}

      {q && found.length > 0 && (
        <section className="search-section">
          <h2 className="section-title">컬렉션 {found.length}</h2>
          <div className="chip-row">
            {found.map((c) => (
              <Link key={c.id} href={`/links?c=${c.id}`} className="btn btn-sm">📁 {c.title}</Link>
            ))}
          </div>
        </section>
      )}

      {q && (
        <section className="search-section">
          {items.length > 0 && <h2 className="section-title">링크</h2>}
          {links.isPending && <div className="spinner" />}
          {links.isError && <p className="muted">검색하지 못했어요. 잠시 뒤 다시 시도해주세요.</p>}
          {settled && items.length === 0 && found.length === 0 && (
            <div className="empty"><div className="icon">🍞</div>&lsquo;{q}&rsquo; 에 맞는 링크가 없어요.</div>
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
        </section>
      )}

      <Reader target={reading} onClose={() => setReading(null)} />
    </>
  );
}
