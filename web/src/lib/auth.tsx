"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { api } from "./api.ts";
import { deviceKey } from "./device.ts";
import type { MyProfile } from "./types.ts";

type Status = "loading" | "authenticated" | "anonymous";

type AuthContextValue = {
  status: Status;
  me: MyProfile | null;
  signInWithKakaoCode(code: string, redirectUri: string): Promise<void>;
  signInWithApple(idToken: string): Promise<void>;
  signOut(): Promise<void>;
  withdraw(): Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [status, setStatus] = useState<Status>("loading");
  const [me, setMe] = useState<MyProfile | null>(null);

  const loadMe = useCallback(async () => {
    setMe(await api.get<MyProfile>("/api/v1/users/me"));
    setStatus("authenticated");
  }, []);

  // 새로고침마다 쿠키로 access token 을 다시 받는다 (메모리에만 두기 때문)
  useEffect(() => {
    const off = api.onTokenChange((token) => {
      if (!token) {
        setMe(null);
        setStatus("anonymous");
      }
    });
    api.refreshAccessToken().then((token) => (token ? loadMe() : setStatus("anonymous"))).catch(() => setStatus("anonymous"));
    return () => {
      off();
    };
  }, [loadMe]);

  const signIn = useCallback(
    async (body: Record<string, string>) => {
      const res = await api.post<{ accessToken: string }>("/api/v1/auth/web/sign-in", { ...body, deviceKey: deviceKey() });
      api.setAccessToken(res.accessToken);
      await loadMe();
    },
    [loadMe],
  );

  const value = useMemo<AuthContextValue>(
    () => ({
      status,
      me,
      signInWithKakaoCode: (code, redirectUri) => signIn({ provider: "KAKAO", code, redirectUri }),
      signInWithApple: (idToken) => signIn({ provider: "APPLE", idToken }),
      async signOut() {
        await api.post("/api/v1/auth/web/sign-out").catch(() => undefined);
        api.setAccessToken(null);
      },
      async withdraw() {
        await api.delete("/api/v1/users/me");
        await api.post("/api/v1/auth/web/sign-out").catch(() => undefined);
        api.setAccessToken(null);
      },
    }),
    [status, me, signIn],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("AuthProvider 안에서만 쓸 수 있어요");
  return ctx;
}
