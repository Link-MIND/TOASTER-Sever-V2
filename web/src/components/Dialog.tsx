"use client";

import { useEffect, useRef, useState, type FormEvent, type ReactNode } from "react";

/** 브라우저 기본 <dialog> (포커스 가두기, Esc 닫기 내장) */
export function Dialog({ open, onClose, children }: { open: boolean; onClose(): void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    if (open && !el.open) el.showModal();
    if (!open && el.open) el.close();
  }, [open]);
  return (
    <dialog ref={ref} className="dialog" onClose={onClose} onClick={(e) => e.target === ref.current && onClose()}>
      {open && children}
    </dialog>
  );
}

export function PromptDialog(props: {
  open: boolean;
  title: string;
  initial?: string;
  placeholder?: string;
  maxLength?: number;
  submitLabel?: string;
  onSubmit(value: string): void | Promise<void>;
  onClose(): void;
}) {
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <PromptForm {...props} />
    </Dialog>
  );
}

function PromptForm(props: Parameters<typeof PromptDialog>[0]) {
  const [value, setValue] = useState(props.initial ?? "");
  const [busy, setBusy] = useState(false);
  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!value.trim()) return;
    setBusy(true);
    try {
      await props.onSubmit(value.trim());
      props.onClose();
    } finally {
      setBusy(false);
    }
  }
  return (
    <form className="dialog-body" onSubmit={submit}>
      <h2 className="dialog-title">{props.title}</h2>
      <input
        className="input"
        autoFocus
        value={value}
        maxLength={props.maxLength}
        placeholder={props.placeholder}
        onChange={(e) => setValue(e.target.value)}
      />
      <div className="dialog-actions">
        <button type="button" className="btn" onClick={props.onClose}>취소</button>
        <button className="btn btn-primary" disabled={busy || !value.trim()}>{props.submitLabel ?? "저장"}</button>
      </div>
    </form>
  );
}

export function ConfirmDialog(props: {
  open: boolean;
  title: string;
  message?: ReactNode;
  confirmLabel: string;
  danger?: boolean;
  onConfirm(): void | Promise<void>;
  onClose(): void;
}) {
  const [busy, setBusy] = useState(false);
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <div className="dialog-body">
        <h2 className="dialog-title">{props.title}</h2>
        {props.message && <div className="muted">{props.message}</div>}
        <div className="dialog-actions">
          <button className="btn" onClick={props.onClose}>취소</button>
          <button
            className={`btn ${props.danger ? "btn-danger" : "btn-primary"}`}
            disabled={busy}
            onClick={async () => {
              setBusy(true);
              try {
                await props.onConfirm();
                props.onClose();
              } finally {
                setBusy(false);
              }
            }}
          >
            {props.confirmLabel}
          </button>
        </div>
      </div>
    </Dialog>
  );
}
