/** 고른 아바타 이미지, 없으면 닉네임 첫 글자 */
export function ProfileAvatar({ nickname, imageUrl, size = 30 }: { nickname: string | null; imageUrl?: string | null; size?: number }) {
  const style = { width: size, height: size, fontSize: Math.round(size * 0.42) };
  if (imageUrl) {
    // eslint-disable-next-line @next/next/no-img-element -- 작은 정적 그림이라 next/image 최적화가 필요 없다
    return <img className="avatar avatar-img" src={imageUrl} alt="" style={style} />;
  }
  return <div className="avatar" style={style}>{Array.from(nickname ?? "?")[0] ?? "?"}</div>;
}
