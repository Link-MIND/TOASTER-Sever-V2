import type { Problem } from "./types.ts";

export class ApiError extends Error {
  readonly status: number;
  readonly code: string | undefined;
  /** 에러 응답 전체 (예: IMPORT_LIMIT_EXCEEDED 의 remaining) */
  readonly problem: Record<string, unknown>;

  constructor(status: number, code: string | undefined, message: string, problem: Record<string, unknown> = {}) {
    super(message);
    this.status = status;
    this.code = code;
    this.problem = problem;
  }
}

type Method = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";
type Listener = (token: string | null) => void;

const REISSUE_PATH = "/api/v1/auth/web/reissue";

/**
 * access token 은 메모리에만 둔다 (XSS 로 훔쳐갈 저장소가 없다).
 * refresh token 은 httpOnly 쿠키라 JS 가 볼 수 없고, 재발급 API 에만 자동으로 실린다.
 */
export function createApiClient(fetchImpl: typeof fetch = (...args) => fetch(...args)) {
  let accessToken: string | null = null;
  let refreshing: Promise<string | null> | null = null;
  const listeners = new Set<Listener>();

  function setAccessToken(token: string | null) {
    accessToken = token;
    listeners.forEach((listener) => listener(token));
  }

  function onTokenChange(listener: Listener) {
    listeners.add(listener);
    return () => listeners.delete(listener);
  }

  /** 동시에 여러 요청이 401 을 받아도 재발급은 한 번만 한다 (refresh token 이 회전되므로 중요). */
  function refreshAccessToken(): Promise<string | null> {
    refreshing ??= (async () => {
      try {
        const res = await fetchImpl(REISSUE_PATH, { method: "POST", credentials: "same-origin" });
        if (!res.ok) {
          setAccessToken(null);
          return null;
        }
        const body = (await res.json()) as { accessToken: string };
        setAccessToken(body.accessToken);
        return body.accessToken;
      } catch {
        setAccessToken(null);
        return null;
      } finally {
        refreshing = null;
      }
    })();
    return refreshing;
  }

  async function request<T>(method: Method, path: string, body?: unknown): Promise<T> {
    const send = (token: string | null) =>
      fetchImpl(path, {
        method,
        credentials: "same-origin",
        headers: {
          ...(body === undefined ? {} : { "Content-Type": "application/json" }),
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: body === undefined ? undefined : JSON.stringify(body),
      });

    let res = await send(accessToken);
    if (res.status === 401 && !path.startsWith("/api/v1/auth/web/")) {
      const token = await refreshAccessToken();
      if (token) {
        res = await send(token);
      }
    }
    if (!res.ok) {
      const problem = (await res.json().catch(() => ({ status: res.status }))) as Problem;
      throw new ApiError(res.status, problem.code, problem.detail ?? `요청에 실패했어요 (${res.status})`, problem);
    }
    if (res.status === 204) {
      return undefined as T;
    }
    return (await res.json()) as T;
  }

  return {
    get: <T>(path: string) => request<T>("GET", path),
    post: <T>(path: string, body?: unknown) => request<T>("POST", path, body),
    put: <T>(path: string, body?: unknown) => request<T>("PUT", path, body),
    patch: <T>(path: string, body?: unknown) => request<T>("PATCH", path, body),
    delete: <T>(path: string) => request<T>("DELETE", path),
    getAccessToken: () => accessToken,
    setAccessToken,
    onTokenChange,
    refreshAccessToken,
  };
}

export type ApiClient = ReturnType<typeof createApiClient>;

export const api = createApiClient();
