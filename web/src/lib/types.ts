// Spring 서버 응답 모양 (toaster-v2 의 *Response record 와 1:1)

export type Preview = {
  title: string | null;
  description: string | null;
  imageUrl: string | null;
  siteName: string | null;
  /** iframe 임베드 허용 여부. false 면 새 탭으로 연다 */
  frameable: boolean;
};

export type Link = {
  id: number;
  url: string;
  title: string;
  read: boolean;
  collectionIds: number[];
  createdAt: string;
  updatedAt: string;
  preview: Preview | null;
};

export type LinkPage = { items: Link[]; nextCursor: number | null };

/** 이번 주(기기 시간대의 월요일 0시부터) 저장한 수와 읽은 수 */
export type WeeklyStats = { weekStart: string; saved: number; read: number };

export type Count = { total: number; unread: number };
export type LinkCounts = {
  all: Count;
  unassigned: Count;
  collections: { collectionId: number; count: Count }[];
};

export type Collection = {
  id: number;
  title: string;
  sortOrder: number;
  lastOpenedAt: string | null;
  createdAt: string;
  updatedAt: string;
};
export type CollectionSort = "MANUAL" | "RECENTLY_OPENED";

export type MemberRole = "OWNER" | "EDITOR" | "VIEWER";

/** POST /shared-collections/{id}/items/import 결과 */
export type ImportResult = { added: number; rekindled: number; unchanged: number; skipped: number };
/** 한 번에(그리고 한 시간에) 공용 컬렉션에 넣을 수 있는 링크 수. 서버 SpreadGuard 와 같게 */
export const MAX_IMPORT_LINKS = 30;

export type SharedCollection = {
  id: number;
  title: string;
  ownerId: number;
  myRole: MemberRole;
  memberCount: number;
  createdAt: string;
  updatedAt: string;
};

export type Member = { userId: number; nickname: string | null; role: MemberRole; joinedAt: string };
/** 초대 링크는 만든 지 7일 뒤(expiresAt) 만료된다. 만료된 링크는 서버가 목록에서 뺀다 */
export type Invite = { id: number; role: MemberRole; url: string; createdAt: string; expiresAt: string };

export type SharedCollectionDetail = {
  id: number;
  title: string;
  ownerId: number;
  myRole: MemberRole;
  members: Member[];
  invites: Invite[];
  createdAt: string;
  updatedAt: string;
};

export type SharedItem = {
  id: number;
  url: string;
  title: string;
  addedBy: { userId: number; nickname: string | null } | null;
  addedAt: string;
  /** 이 시각까지 올린 사람 외에 아무도 안 읽으면 탄다 */
  burnsAt: string;
  /** 누군가 읽어서 영구히 지켜진 토스트 */
  saved: boolean;
  burnt: boolean;
  readCount: number;
  readByMe: boolean;
  preview: Preview | null;
};
export type SharedItemPage = { items: SharedItem[]; nextCursor: number | null };

export type InvitePreview = {
  collectionTitle: string;
  ownerNickname: string | null;
  memberCount: number;
  itemCount: number;
  role: MemberRole;
};

export type MyProfile = {
  userId: number;
  nickname: string;
  /** 고른 아바타 이미지. 고르지 않았으면 null → 닉네임 첫 글자 */
  profileImageUrl: string | null;
  /** 고른 아바타 key (예: "crust") */
  avatar: string | null;
  providers: ("KAKAO" | "APPLE")[];
};

export type AvatarOption = { key: string; imageUrl: string | null };

/** 서버 User.MAX_CHOSEN_NICKNAME_LENGTH 와 같게 (글자 수, 이모지도 한 글자) */
export const MAX_NICKNAME_LENGTH = 10;

/** RFC 9457 ProblemDetail + 서버 에러 코드 */
export type Problem = { status: number; detail?: string; code?: string; [key: string]: unknown };
