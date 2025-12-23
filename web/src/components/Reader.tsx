"use client";

import { useEffect } from "react";
import { hostOf, isWebUrl } from "@/lib/time";

export type ReadingTarget = { url: string; title: string };

/**
 * 링크를 옆에 펼쳐서 보는 웹뷰 패널 (Mac 앱의 "웹뷰로 펼쳐 보기" 를 웹에서).
 * iframe 을 허용하지 않는 사이트(frameable=false)는 호출하는 쪽에서 새 탭으로 연다.
 */
export function Reader({ target, onClose }: { target: ReadingTarget | null; onClose(): void }) {
  useEffect(() => {
    if (!target) return;
    const onKey = (e: KeyboardEvent) => e.key === "Escape" && onClose();
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [target, onClose]);

  if (!target || !isWebUrl(target.url)) return null;
  return (
    <aside className="reader" aria-label="링크 보기">
      <div className="reader-bar">
        <div className="title">
          {target.title}
          <div className="faint">{hostOf(target.url)}</div>
        </div>
        <a className="btn btn-sm" href={target.url} target="_blank" rel="noopener noreferrer">새 탭 ↗</a>
        <button className="btn btn-sm btn-icon" onClick={onClose} aria-label="닫기">✕</button>
      </div>
      <iframe
        key={target.url}
        src={target.url}
        title={target.title}
        sandbox="allow-scripts allow-same-origin allow-popups allow-forms"
        referrerPolicy="no-referrer"
      />
    </aside>
  );
}

/**
 * frameable 이면 패널로, 아니면 새 탭으로.
 * 우리 사이트 주소는 패널에 넣지 않는다: 같은 origin 에 allow-scripts + allow-same-origin 이면 sandbox 가 무의미해진다.
 */
export function openLink(
  target: ReadingTarget & { frameable: boolean | undefined },
  setReading: (t: ReadingTarget) => void,
) {
  if (!isWebUrl(target.url)) return;
  if (target.frameable && new URL(target.url).origin !== window.location.origin) {
    setReading({ url: target.url, title: target.title });
  } else {
    window.open(target.url, "_blank", "noopener,noreferrer");
  }
}
