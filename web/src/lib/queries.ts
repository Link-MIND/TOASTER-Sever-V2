"use client";

import { useInfiniteQuery, useQuery } from "@tanstack/react-query";
import { api } from "./api.ts";
import type {
  Collection,
  CollectionSort,
  LinkCounts,
  LinkPage,
  SharedCollection,
  SharedCollectionDetail,
  SharedItemPage,
  WeeklyStats,
} from "./types.ts";

/** 캐시 키. 변경 후 invalidate 할 때 같은 키를 쓴다. */
export const keys = {
  links: ["links"] as const,
  counts: ["counts"] as const,
  collections: ["collections"] as const,
  collectionQuota: ["collections", "quota"] as const,
  shared: ["shared"] as const,
  sharedDetail: (id: number) => ["shared", id] as const,
  sharedItems: (id: number) => ["shared", id, "items"] as const,
};

export type LinkScope = { kind: "all" } | { kind: "unassigned" } | { kind: "collection"; id: number };
export type ReadFilter = "all" | "unread" | "read";

export function useLinks(scope: LinkScope, read: ReadFilter) {
  return useInfiniteQuery({
    queryKey: [...keys.links, scope, read],
    initialPageParam: null as number | null,
    queryFn: ({ pageParam }) => {
      const params = new URLSearchParams({ size: "30" });
      if (pageParam) params.set("cursor", String(pageParam));
      if (read !== "all") params.set("read", String(read === "read"));
      if (scope.kind === "unassigned") params.set("unassigned", "true");
      if (scope.kind === "collection") params.set("collectionId", String(scope.id));
      return api.get<LinkPage>(`/api/v1/links?${params}`);
    },
    getNextPageParam: (last) => last.nextCursor,
  });
}

/** keys.links 아래에 둬서 링크가 바뀔 때 함께 다시 불러온다 */
export function useLinkSearch(q: string) {
  return useInfiniteQuery({
    queryKey: [...keys.links, "search", q],
    enabled: q.length > 0,
    initialPageParam: null as number | null,
    queryFn: ({ pageParam }) => {
      const params = new URLSearchParams({ q, size: "30" });
      if (pageParam) params.set("cursor", String(pageParam));
      return api.get<LinkPage>(`/api/v1/links/search?${params}`);
    },
    getNextPageParam: (last) => last.nextCursor,
  });
}

export function useCollectionSearch(q: string) {
  return useQuery({
    queryKey: [...keys.collections, "search", q],
    enabled: q.length > 0,
    queryFn: () =>
      api.get<{ items: Collection[] }>(`/api/v1/collections/search?${new URLSearchParams({ q })}`).then((r) => r.items),
  });
}

export function useWeeklyStats() {
  return useQuery({
    queryKey: [...keys.links, "weekly"],
    queryFn: () => {
      const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone || "Asia/Seoul";
      return api.get<WeeklyStats>(`/api/v1/links/weekly-stats?${new URLSearchParams({ timezone })}`);
    },
  });
}

export function useCounts() {
  return useQuery({ queryKey: keys.counts, queryFn: () => api.get<LinkCounts>("/api/v1/links/counts") });
}

/** 컬렉션 한도: 기본 10개, 앱에서 리워드 광고를 볼 때마다 +5, 최대 max. 웹에는 광고가 없다 */
export function useCollectionQuota() {
  return useQuery({
    queryKey: keys.collectionQuota,
    queryFn: () => api.get<{ used: number; limit: number; max: number }>("/api/v1/collections/quota"),
  });
}

export function useCollections(sort: CollectionSort) {
  return useQuery({
    queryKey: [...keys.collections, sort],
    queryFn: () => api.get<{ items: Collection[] }>(`/api/v1/collections?sort=${sort}`).then((r) => r.items),
  });
}

export function useSharedCollections() {
  return useQuery({
    queryKey: keys.shared,
    queryFn: () => api.get<{ items: SharedCollection[] }>("/api/v1/shared-collections").then((r) => r.items),
  });
}

export function useSharedCollection(id: number) {
  return useQuery({
    queryKey: keys.sharedDetail(id),
    queryFn: () => api.get<SharedCollectionDetail>(`/api/v1/shared-collections/${id}`),
  });
}

export function useSharedItems(id: number, burnt: boolean) {
  return useInfiniteQuery({
    queryKey: [...keys.sharedItems(id), burnt],
    initialPageParam: null as number | null,
    queryFn: ({ pageParam }) => {
      const params = new URLSearchParams({ size: "30", burnt: String(burnt) });
      if (pageParam) params.set("cursor", String(pageParam));
      return api.get<SharedItemPage>(`/api/v1/shared-collections/${id}/items?${params}`);
    },
    getNextPageParam: (last) => last.nextCursor,
  });
}
