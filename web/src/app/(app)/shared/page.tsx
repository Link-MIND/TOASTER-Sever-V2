"use client";

import Link from "next/link";
import { ROLE_LABEL } from "@/components/MembersPanel";
import { relativeTime } from "@/lib/time";
import { useSharedCollections } from "@/lib/queries";

export default function SharedListPage() {
  const shared = useSharedCollections();
  return (
    <>
      <div className="page-head">
        <h1 className="page-title">공용 컬렉션</h1>
      </div>
      <p className="muted" style={{ marginTop: -8 }}>
        친구들과 링크를 모아요. 올라온 지 7일 안에 아무도 안 읽으면 토스트가 타버려요 🔥
      </p>
      {shared.isPending && <div className="spinner" />}
      {shared.isSuccess && shared.data.length === 0 && (
        <div className="empty">
          <div className="icon">👥</div>
          아직 참여한 공용 컬렉션이 없어요. 왼쪽 ＋ 로 만들거나 친구의 초대 링크를 열어보세요.
        </div>
      )}
      <div className="grid-cards">
        {shared.data?.map((s) => (
          <Link key={s.id} href={`/shared/${s.id}`} className="card sc-card">
            <div style={{ fontSize: 26 }}>🔥</div>
            <strong style={{ fontSize: 17 }}>{s.title}</strong>
            <div className="faint">{ROLE_LABEL[s.myRole]} · 멤버 {s.memberCount}명 · {relativeTime(s.updatedAt)} 업데이트</div>
          </Link>
        ))}
      </div>
    </>
  );
}
