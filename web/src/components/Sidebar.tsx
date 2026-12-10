"use client";

import { Logo } from "@/components/Logo";
import { useQueryClient } from "@tanstack/react-query";
import Link from "next/link";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState } from "react";
import { ConfirmDialog, Dialog, PromptDialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { api } from "@/lib/api";
import { ApiError } from "@/lib/api";
import { keys, useCollectionQuota, useCollections, useCounts, useSharedCollections } from "@/lib/queries";
import type { Collection, CollectionSort } from "@/lib/types";

const SORT_KEY = "toaster.collectionSort";

export function Sidebar({ open }: { open: boolean }) {
  return (
    <nav className={`sidebar${open ? " open" : ""}`}>
      <Link href="/links" className="brand"><span className="brand-mark"><Logo size={28} /></span>Toaster</Link>
      <SidebarSearch />
      <Suspense>
        <SidebarNav />
      </Suspense>
    </nav>
  );
}

/** Enter 를 누르면 검색 화면으로. 검색 화면에서는 타이핑하는 대로 결과가 바뀐다 */
function SidebarSearch() {
  const router = useRouter();
  const [q, setQ] = useState("");
  return (
    <form role="search" className="sidebar-search" onSubmit={(e) => {
      e.preventDefault();
      const value = q.trim();
      router.push(value ? `/search?${new URLSearchParams({ q: value })}` : "/search");
      setQ("");
    }}>
      <input className="input" id="sidebar-search" type="search" placeholder="🔎 링크·컬렉션 검색" maxLength={100}
             aria-label="링크와 컬렉션 검색" value={q} onChange={(e) => setQ(e.target.value)} />
    </form>
  );
}

function SidebarNav() {
  const pathname = usePathname();
  const scope = useSearchParams().get("c");
  const [sort, setSort] = useState<CollectionSort>("MANUAL");
  const counts = useCounts();
  const collections = useCollections(sort);
  const shared = useSharedCollections();
  const queryClient = useQueryClient();
  const notice = useNotice();
  const router = useRouter();
  const [creating, setCreating] = useState(false);
  const [renaming, setRenaming] = useState<Collection | null>(null);
  const [deleting, setDeleting] = useState<Collection | null>(null);
  const [creatingShared, setCreatingShared] = useState(false);

  useEffect(() => {
    try {
      const saved = localStorage.getItem(SORT_KEY);
      if (saved === "MANUAL" || saved === "RECENTLY_OPENED") setSort(saved);
    } catch {}
  }, []);

  function changeSort(next: CollectionSort) {
    setSort(next);
    try { localStorage.setItem(SORT_KEY, next); } catch {}
  }

  const quota = useCollectionQuota();
  const atLimit = quota.data !== undefined && quota.data.used >= quota.data.limit;
  const [limitOpen, setLimitOpen] = useState(false);

  // keys.collections 가 quota 키의 앞부분이라 함께 새로 받는다
  const refresh = () => Promise.all([
    queryClient.invalidateQueries({ queryKey: keys.collections }),
    queryClient.invalidateQueries({ queryKey: keys.counts }),
    queryClient.invalidateQueries({ queryKey: keys.links }),
  ]);

  async function move(list: Collection[], index: number, delta: number) {
    const ordered = [...list];
    const [item] = ordered.splice(index, 1);
    ordered.splice(index + delta, 0, item);
    await notice.run(async () => {
      await api.put("/api/v1/collections/order", { collectionIds: ordered.map((c) => c.id) });
      await refresh();
    });
  }

  const countOf = (id: number) => counts.data?.collections.find((c) => c.collectionId === id)?.count;
  const onLinks = pathname === "/links";
  const list = collections.data ?? [];

  return (
    <>
      <div className="nav-section">
        <div className="nav-title">내 링크</div>
        <NavItem href="/links" active={onLinks && !scope} label="전체" icon="🍞"
                 total={counts.data?.all.total} unread={counts.data?.all.unread} />
        <NavItem href="/links?c=unassigned" active={onLinks && scope === "unassigned"} label="미분류" icon="🧺"
                 total={counts.data?.unassigned.total} unread={counts.data?.unassigned.unread} />
      </div>

      <div className="nav-section">
        <div className="nav-title">
          컬렉션
          {quota.data && (
            <span title={`컬렉션 ${quota.data.used}개 / 최대 ${quota.data.limit}개`}
              style={{ fontWeight: 500, letterSpacing: 0, color: atLimit ? "var(--danger)" : undefined }}>
              {quota.data.used}/{quota.data.limit}
            </span>
          )}
          <span className="spacer" />
          <span className="seg">
            <button className={sort === "MANUAL" ? "on" : ""} onClick={() => changeSort("MANUAL")}>순서</button>
            <button className={sort === "RECENTLY_OPENED" ? "on" : ""} onClick={() => changeSort("RECENTLY_OPENED")}>최근</button>
          </span>
          <button className="btn btn-ghost btn-sm btn-icon" aria-label="컬렉션 만들기"
            onClick={() => (atLimit ? setLimitOpen(true) : setCreating(true))}>＋</button>
        </div>
        {list.map((c, i) => {
          const count = countOf(c.id);
          return (
            <div key={c.id} className="row" style={{ gap: 2 }}>
              <NavItem href={`/links?c=${c.id}`} active={onLinks && scope === String(c.id)} label={c.title} icon="📁"
                       total={count?.total ?? 0} unread={count?.unread} />
              <CollectionMenu
                canUp={sort === "MANUAL" && i > 0}
                canDown={sort === "MANUAL" && i < list.length - 1}
                onUp={() => move(list, i, -1)}
                onDown={() => move(list, i, 1)}
                onRename={() => setRenaming(c)}
                onDelete={() => setDeleting(c)}
              />
            </div>
          );
        })}
        {collections.isSuccess && list.length === 0 && <p className="faint" style={{ padding: "0 10px" }}>＋ 를 눌러 첫 컬렉션을 만들어보세요</p>}
      </div>

      <div className="nav-section">
        <div className="nav-title">
          공용 컬렉션
          <span className="spacer" />
          <button className="btn btn-ghost btn-sm btn-icon" aria-label="공용 컬렉션 만들기" onClick={() => setCreatingShared(true)}>＋</button>
        </div>
        {(shared.data ?? []).map((s) => (
          <NavItem key={s.id} href={`/shared/${s.id}`} active={pathname === `/shared/${s.id}`} label={s.title}
                   icon="🔥" total={s.memberCount} suffix="명" />
        ))}
        <NavItem href="/shared" active={pathname === "/shared"} label="모두 보기" icon="👥" />
      </div>

      <div className="spacer" />
      <div className="nav-section">
        <NavItem href="/me" active={pathname === "/me"} label="마이페이지" icon="🙂" />
      </div>

      <PromptDialog open={creating} title="새 컬렉션" placeholder="예: 읽을거리, 여행, 개발" maxLength={30}
        submitLabel="만들기" onClose={() => setCreating(false)}
        onSubmit={(title) => notice.run(async () => {
          try {
            await api.post("/api/v1/collections", { title });
          } catch (e) {
            // 서버 문구는 "광고를 보면…" 이라 웹에서는 웹용 안내를 띄운다
            if (e instanceof ApiError && e.code === "COLLECTION_LIMIT_EXCEEDED") {
              setLimitOpen(true);
              await refresh();
              return;
            }
            throw e;
          }
          await refresh();
        })} />
      <CollectionLimitDialog open={limitOpen} limit={quota.data?.limit} onClose={() => setLimitOpen(false)} />
      <PromptDialog open={renaming !== null} title="컬렉션 이름 바꾸기" initial={renaming?.title} maxLength={30}
        onClose={() => setRenaming(null)}
        onSubmit={(title) => notice.run(async () => {
          await api.patch(`/api/v1/collections/${renaming!.id}/title`, { title });
          await refresh();
        })} />
      <ConfirmDialog open={deleting !== null} title={`'${deleting?.title}' 컬렉션을 지울까요?`}
        message="담겨 있던 링크는 지워지지 않고 미분류로 남아요." confirmLabel="지우기" danger
        onClose={() => setDeleting(null)}
        onConfirm={() => notice.run(async () => {
          await api.delete(`/api/v1/collections/${deleting!.id}`);
          await refresh();
        }, "컬렉션을 지웠어요")} />
      <PromptDialog open={creatingShared} title="새 공용 컬렉션" placeholder="친구들과 함께 굽는 컬렉션" maxLength={30}
        submitLabel="만들기" onClose={() => setCreatingShared(false)}
        onSubmit={(title) => notice.run(async () => {
          const created = await api.post<{ id: number }>("/api/v1/shared-collections", { title });
          await queryClient.invalidateQueries({ queryKey: keys.shared });
          router.push(`/shared/${created.id}`);
        })} />
    </>
  );
}

function NavItem(props: {
  href: string; active: boolean; label: string; icon: string;
  total?: number; unread?: number; suffix?: string;
}) {
  return (
    <Link href={props.href} className={`nav-item${props.active ? " active" : ""}`} style={{ flex: 1, minWidth: 0 }}>
      <span>{props.icon}</span>
      <span style={{ overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>{props.label}</span>
      {props.unread ? <span className="unread" style={{ marginLeft: "auto" }}>{props.unread}</span>
        : props.total !== undefined && <span className="count">{props.total}{props.suffix ?? ""}</span>}
    </Link>
  );
}

function CollectionMenu(props: {
  canUp: boolean; canDown: boolean;
  onUp(): void; onDown(): void; onRename(): void; onDelete(): void;
}) {
  const [open, setOpen] = useState(false);
  return (
    <div style={{ position: "relative" }}>
      <button className="btn btn-ghost btn-sm btn-icon" aria-label="컬렉션 메뉴" onClick={() => setOpen((o) => !o)}>⋯</button>
      {open && (
        <div className="card" style={{ position: "absolute", right: 0, top: 32, zIndex: 5, padding: 4, minWidth: 140 }}
             onMouseLeave={() => setOpen(false)}>
          {[
            props.canUp && ["위로", props.onUp],
            props.canDown && ["아래로", props.onDown],
            ["이름 바꾸기", props.onRename],
            ["지우기", props.onDelete],
          ].filter(Boolean).map((entry) => {
            const [label, action] = entry as [string, () => void];
            return (
              <button key={label} className="btn btn-ghost btn-sm" style={{ width: "100%", justifyContent: "flex-start" }}
                      onClick={() => { setOpen(false); action(); }}>
                {label}
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
}

/**
 * 웹에는 광고가 없다(AdMob 은 앱 전용, 웹 리워드는 서버가 확인할 수 없음). 한도는 앱에서만 늘린다.
 * 앱 안내는 리워드가 들어간 새 iOS 앱이 나와 NEXT_PUBLIC_APP_STORE_URL 이 채워졌을 때만 보인다.
 */
function CollectionLimitDialog({ open, limit, onClose }: { open: boolean; limit: number | undefined; onClose(): void }) {
  const appStore = process.env.NEXT_PUBLIC_APP_STORE_URL;
  return (
    <Dialog open={open} onClose={onClose}>
      <div className="dialog-body">
        <h2 className="dialog-title">컬렉션을 더 만들 수 없어요</h2>
        <p style={{ margin: 0 }}>
          지금은 컬렉션을 {limit ?? "정해진"}개까지 만들 수 있어요. 안 쓰는 컬렉션을 지우면 다시 만들 수 있어요.
          {" "}컬렉션을 지워도 담긴 링크는 미분류로 남아요.
        </p>
        {appStore && (
          <p className="faint" style={{ margin: 0 }}>
            토스터 iPhone 앱에서 광고를 한 번 보면 5개씩 더 만들 수 있어요. 늘어난 한도는 웹에도 그대로 적용돼요.
          </p>
        )}
        <div className="dialog-actions">
          {appStore && <a className="btn" href={appStore} target="_blank" rel="noopener noreferrer">App Store</a>}
          <button className="btn btn-primary" onClick={onClose}>확인</button>
        </div>
      </div>
    </Dialog>
  );
}
