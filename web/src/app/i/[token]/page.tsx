import type { Metadata } from "next";
import { cache } from "react";
import type { InvitePreview } from "@/lib/types";
import { JoinInvite } from "./JoinInvite";

type Props = { params: Promise<{ token: string }> };

const API_ORIGIN = process.env.API_ORIGIN ?? "http://localhost:8080";

/**
 * 카카오톡 / X 의 미리보기 카드는 이 페이지의 OG 태그를 읽는다 (서버에서 렌더링).
 * 앱이 설치돼 있으면 Universal Link / App Link 로 앱이 대신 열린다.
 * generateMetadata 와 페이지가 같은 요청을 두 번 보내지 않도록 cache 로 묶는다.
 */
const fetchPreview = cache(async (token: string): Promise<InvitePreview | null> => {
  const res = await fetch(`${API_ORIGIN}/api/v1/invites/${encodeURIComponent(token)}`, { cache: "no-store" });
  if (res.status === 404) return null;
  if (!res.ok) throw new Error(`invite preview failed: ${res.status}`);
  return (await res.json()) as InvitePreview;
});

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const { token } = await params;
  const preview = await fetchPreview(token);
  if (!preview) {
    return { title: "만료된 초대", robots: { index: false } };
  }
  const who = preview.ownerNickname ? `${preview.ownerNickname}님의` : "친구의";
  const title = `${who} '${preview.collectionTitle}' 공용 컬렉션에 초대받았어요`;
  const description = `멤버 ${preview.memberCount}명 · 토스트 ${preview.itemCount}개. 함께 링크를 모으고, 타기 전에 읽어주세요 🍞`;
  return {
    title,
    description,
    robots: { index: false },
    openGraph: { title, description, url: `/i/${token}`, type: "website", images: ["/og.png"] },
    twitter: { card: "summary_large_image", title, description, images: ["/og.png"] },
  };
}

export default async function InvitePage({ params }: Props) {
  const { token } = await params;
  const preview = await fetchPreview(token);
  return (
    <main className="center-page">
      <div className="card hero">
        {preview ? (
          <>
            <div className="big">🔥</div>
            <p className="muted" style={{ margin: 0 }}>{preview.ownerNickname ?? "친구"}님이 초대했어요</p>
            <h1>{preview.collectionTitle}</h1>
            <div className="row" style={{ justifyContent: "center", flexWrap: "wrap" }}>
              <span className="badge">👥 멤버 {preview.memberCount}명</span>
              <span className="badge">🍞 토스트 {preview.itemCount}개</span>
              <span className="badge badge-butter">{preview.role === "EDITOR" ? "링크를 올릴 수 있어요" : "구경만 할 수 있어요"}</span>
            </div>
            <p className="faint" style={{ margin: 0 }}>올라온 지 7일 안에 아무도 읽지 않으면 토스트가 타버려요.</p>
            <JoinInvite token={token} />
            <StoreLinks />
          </>
        ) : (
          <>
            <div className="big">🥲</div>
            <h1>만료된 초대 링크예요</h1>
            <p className="muted" style={{ margin: 0 }}>방장에게 새 링크를 부탁해보세요.</p>
            <a className="btn" href="/links">Toaster 열기</a>
          </>
        )}
      </div>
    </main>
  );
}

/**
 * Google Play 는 넣지 않는다: 업데이트할 수 없는 구 Android 앱에는 공용 컬렉션 화면이 없어 초대를 열 수 없다 (웹으로 참여).
 */
function StoreLinks() {
  const ios = process.env.NEXT_PUBLIC_APP_STORE_URL;
  if (!ios) return null;
  return (
    <div className="row" style={{ justifyContent: "center" }}>
      <span className="faint">iPhone 앱으로 보기</span>
      <a className="btn btn-sm" href={ios}>App Store</a>
    </div>
  );
}
