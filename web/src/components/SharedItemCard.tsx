"use client";

import { Thumb } from "@/components/Thumb";
import { useState } from "react";
import { ConfirmDialog, Dialog } from "@/components/Dialog";
import { useNotice } from "@/components/Notice";
import { openLink, type ReadingTarget } from "@/components/Reader";
import { api } from "@/lib/api";
import { isTrustedHost, linkHost, trustHost } from "@/lib/linkSafety";
import { burnState, relativeTime } from "@/lib/time";
import type { SharedItem } from "@/lib/types";

const REPORT_REASONS = [
  { value: "PHISHING_OR_MALWARE", label: "피싱·악성코드·사기" },
  { value: "SPAM", label: "광고·도배" },
  { value: "INAPPROPRIATE", label: "음란·폭력·혐오" },
  { value: "OTHER", label: "기타" },
] as const;

export function SharedItemCard(props: {
  collectionId: number;
  item: SharedItem;
  now: number;
  myId: number;
  canDelete: boolean;
  onChanged(): Promise<unknown>;
  onRead(target: ReadingTarget): void;
}) {
  const { item } = props;
  const notice = useNotice();
  const [deleting, setDeleting] = useState(false);
  const [leaving, setLeaving] = useState(false);
  const [reporting, setReporting] = useState(false);
  const state = burnState(item, props.now);
  const burnt = state.kind === "burnt";
  const image = item.preview?.imageUrl;
  const { host, warning } = linkHost(item.url);
  const mine = item.addedBy?.userId === props.myId;

  /** 다른 사람이 올린 링크는, 믿는다고 고른 사이트가 아니면 진짜 주소를 보여주고 한 번 묻는다 */
  function open() {
    if (!mine && (warning || !isTrustedHost(host))) setLeaving(true);
    else void go();
  }

  async function go() {
    openLink({ url: item.url, title: item.title, frameable: item.preview?.frameable }, props.onRead);
    if (!item.readByMe) {
      await notice.run(async () => {
        await api.post(`/api/v1/shared-collections/${props.collectionId}/items/${item.id}/read`);
        await props.onChanged();
      });
    }
  }

  return (
    <article className={`card link-card${burnt ? " burnt" : ""}`}>
      <Thumb image={image} onClick={open}>
        {burnt && <span className="thumb-burnt">🔥</span>}
        {item.readByMe && !burnt && <span className="thumb-read">열람</span>}
      </Thumb>
      <div className="link-body">
        <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
          <BurnBadge state={state} />
          {item.readCount > 0 && <span className="faint">👀 {item.readCount}명이 읽었어요</span>}
        </div>
        <div className="link-title" onClick={open} title={item.url}>{item.title}</div>
        <div className="link-meta">
          {/* 사이트가 스스로 적는 이름(og:site_name)이 아니라 실제 도메인 */}
          <span title={item.preview?.siteName ?? undefined}>{host}</span>
          {warning && <span className="badge badge-warn" title={warning}>⚠️ 주소 확인</span>}
          <span>·</span>
          <span>{item.addedBy?.nickname ?? "알 수 없음"} · {relativeTime(item.addedAt)}</span>
        </div>
        <div className="link-actions">
          {burnt && <button className="btn btn-sm" onClick={open}>읽고 되살리기</button>}
          <button className="btn btn-ghost btn-sm" onClick={() => notice.run(
            () => api.post("/api/v1/links", { url: item.url }), "내 링크에 저장했어요")}>
            내 링크에 저장
          </button>
          {props.canDelete && (
            <button className="btn btn-ghost btn-sm btn-danger" onClick={() => setDeleting(true)}>삭제</button>
          )}
          {!mine && <button className="btn btn-ghost btn-sm" onClick={() => setReporting(true)}>신고</button>}
        </div>
      </div>
      <LeaveSiteDialog open={leaving} host={host} url={item.url} warning={warning} addedBy={item.addedBy?.nickname ?? null}
        onClose={() => setLeaving(false)}
        onGo={(trust) => {
          if (trust) trustHost(host);
          setLeaving(false);
          void go();
        }} />
      <ReportDialog open={reporting} onClose={() => setReporting(false)}
        onReport={(reason) => notice.run(async () => {
          const result = await api.post<{ hidden: boolean }>(
            `/api/v1/shared-collections/${props.collectionId}/items/${item.id}/reports`, { reason });
          setReporting(false);
          if (result.hidden) await props.onChanged();
          notice.notify(result.hidden ? "신고가 쌓여 이 링크를 숨겼어요." : "신고했어요. 여러 명이 신고하면 자동으로 숨겨져요.");
        })} />
      <ConfirmDialog open={deleting} title="공용 컬렉션에서 지울까요?" message={item.title} confirmLabel="지우기" danger
        onClose={() => setDeleting(false)}
        onConfirm={() => notice.run(async () => {
          await api.delete(`/api/v1/shared-collections/${props.collectionId}/items/${item.id}`);
          await props.onChanged();
        })} />
    </article>
  );
}

function BurnBadge({ state }: { state: ReturnType<typeof burnState> }) {
  switch (state.kind) {
    case "saved":
      return <span className="badge badge-butter">🍞 지켜진 토스트</span>;
    case "burnt":
      return <span className="badge badge-char">🔥 탔어요</span>;
    case "toasting":
      return <span className={`badge ${state.soon ? "badge-hot" : ""}`}>⏳ {state.label}</span>;
  }
}

function LeaveSiteDialog(props: {
  open: boolean; host: string; url: string; warning: string | null; addedBy: string | null;
  onClose(): void; onGo(trust: boolean): void;
}) {
  const [trust, setTrust] = useState(false);
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <div className="dialog-body">
        <h2 className="dialog-title">토스터 밖의 사이트로 이동해요</h2>
        <div className="card" style={{ padding: "12px 14px", wordBreak: "break-all" }}>
          <strong style={{ fontSize: 18 }}>{props.host}</strong>
          <div className="faint" style={{ marginTop: 4 }}>{props.url.length > 160 ? `${props.url.slice(0, 160)}…` : props.url}</div>
        </div>
        {props.warning && <p style={{ margin: 0, color: "var(--danger)" }}>⚠️ {props.warning}</p>}
        <p className="faint" style={{ margin: 0 }}>
          {props.addedBy ?? "알 수 없는 멤버"}님이 올린 링크예요. 주소가 아는 사이트가 맞는지 확인하고, 로그인·결제 정보를 요구하면 입력하지 마세요.
        </p>
        {!props.warning && (
          <label className="row" style={{ gap: 6 }}>
            <input type="checkbox" checked={trust} onChange={(e) => setTrust(e.target.checked)} />
            <span>{props.host} 는 다시 묻지 않기</span>
          </label>
        )}
        <div className="dialog-actions">
          <button className="btn" onClick={props.onClose}>취소</button>
          <button className="btn btn-primary" onClick={() => props.onGo(trust)}>이동하기</button>
        </div>
      </div>
    </Dialog>
  );
}

function ReportDialog(props: { open: boolean; onClose(): void; onReport(reason: string): void }) {
  const [reason, setReason] = useState<string>("PHISHING_OR_MALWARE");
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <div className="dialog-body">
        <h2 className="dialog-title">이 링크를 신고할까요?</h2>
        <div className="stack" style={{ gap: 8 }}>
          {REPORT_REASONS.map((r) => (
            <label key={r.value} className="row" style={{ gap: 8 }}>
              <input type="radio" name="report-reason" value={r.value} checked={reason === r.value}
                onChange={() => setReason(r.value)} />
              <span>{r.label}</span>
            </label>
          ))}
        </div>
        <p className="faint" style={{ margin: 0 }}>서로 다른 멤버 3명이 신고하면 자동으로 숨겨져요. 방장은 바로 지울 수 있어요.</p>
        <div className="dialog-actions">
          <button className="btn" onClick={props.onClose}>취소</button>
          <button className="btn btn-danger" onClick={() => props.onReport(reason)}>신고하기</button>
        </div>
      </div>
    </Dialog>
  );
}
