"use client";

import { createContext, useCallback, useContext, useRef, useState, type ReactNode } from "react";
import { ApiError } from "@/lib/api";

type Notice = { text: string; error: boolean };
type NoticeApi = {
  notify(text: string): void;
  fail(error: unknown): void;
  /** 실패하면 에러를 알리고, 성공하면 message 를 알린다 */
  run<T>(action: () => Promise<T>, message?: string): Promise<T | undefined>;
};

const NoticeContext = createContext<NoticeApi | null>(null);

export function errorMessage(error: unknown): string {
  if (error instanceof ApiError) return error.message;
  if (error instanceof Error) return error.message;
  return "문제가 생겼어요. 잠시 뒤 다시 시도해주세요.";
}

export function NoticeProvider({ children }: { children: ReactNode }) {
  const [notice, setNotice] = useState<Notice | null>(null);
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);

  const show = useCallback((text: string, error: boolean) => {
    clearTimeout(timer.current);
    setNotice({ text, error });
    timer.current = setTimeout(() => setNotice(null), 2600);
  }, []);

  const api: NoticeApi = {
    notify: (text) => show(text, false),
    fail: (error) => show(errorMessage(error), true),
    async run(action, message) {
      try {
        const result = await action();
        if (message) show(message, false);
        return result;
      } catch (error) {
        show(errorMessage(error), true);
        return undefined;
      }
    },
  };

  return (
    <NoticeContext.Provider value={api}>
      {children}
      {notice && (
        <div className={`notice${notice.error ? " error" : ""}`} role="status">
          {notice.text}
        </div>
      )}
    </NoticeContext.Provider>
  );
}

export function useNotice(): NoticeApi {
  const ctx = useContext(NoticeContext);
  if (!ctx) throw new Error("NoticeProvider 안에서만 쓸 수 있어요");
  return ctx;
}
