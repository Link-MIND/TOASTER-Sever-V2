"use client";

import { useEffect, useRef, type ReactNode } from "react";

/** 미리보기 이미지가 없거나 못 불러오면 쓰는 기본 썸네일 (구 앱과 같은 그림, 구 앱 API 응답도 이 주소를 준다) */
export const BASIC_THUMBNAIL = "/basic-thumbnail.png";

function showBasic(img: HTMLImageElement) {
  if (!img.src.endsWith(BASIC_THUMBNAIL)) img.src = BASIC_THUMBNAIL;
}

/**
 * 링크 썸네일. no-referrer 로 불러와 다른 사이트의 핫링크 차단을 덜 받고, 실패하면 기본 썸네일로 바꾼다.
 */
export function Thumb({ image, onClick, children }: { image?: string | null; onClick(): void; children?: ReactNode }) {
  const ref = useRef<HTMLImageElement>(null);

  // 서버 렌더링된 <img> 는 React 가 onError 를 붙이기 전에 실패할 수 있다 → 붙은 뒤 한 번 확인
  useEffect(() => {
    const img = ref.current;
    if (img && img.complete && img.naturalWidth === 0) showBasic(img);
  }, [image]);

  return (
    <div className="thumb" onClick={onClick}>
      {/* eslint-disable-next-line @next/next/no-img-element */}
      <img ref={ref} className="thumb-img" src={image || BASIC_THUMBNAIL} alt="" loading="lazy" referrerPolicy="no-referrer"
        onError={(e) => showBasic(e.currentTarget)} />
      {children}
    </div>
  );
}
