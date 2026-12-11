"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { api } from "./api.ts";
import { deviceKey } from "./device.ts";
import type { MyProfile } from "./types.ts";

type Status = "loading" | "authenticated" | "anonymous";

type AuthContextValue = {
  status: Status;
  me: MyProfile | null;
  /** 소셜 계정이 하나도 없는 사용자 (로그인 없이 시작) */
  isGuest: boolean;
  /** 로그인 없이 시작하기: 게스트 계정을 만들고 이 브라우저에 세션을 연다 */
  startAsGuest(): Promise<void>;
  /** 지금 계정에 소셜 계정 연결 (409 SOCIAL_ACCOUNT_IN_USE = 이미 다른 토스터 계정) */
  linkKakaoCode(code: string, redirectUri: string): Promise<void>;
  linkApple(idToken: string): Promise<void>;
  /** 마이페이지: 1~10자 (400 INVALID_NICKNAME) */
  changeNickname(nickname: string): Promise<void>;
  /** 마이페이지: 기본 아바타 key, null 이면 기본(닉네임 첫 글자)으로 */
  changeAvatar(avatar: string | null): Promise<void>;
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

  const startAsGuest = useCallback(async () => {
    const res = await api.post<{ accessToken: string }>("/api/v1/auth/web/guest", { deviceKey: deviceKey() });
    api.setAccessToken(res.accessToken);
    await loadMe();
  }, [loadMe]);

  const link = useCallback(async (body: Record<string, string>) => {
    setMe(await api.post<MyProfile>("/api/v1/auth/web/link", body));
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      status,
      me,
      isGuest: me !== null && me.providers.length === 0,
      startAsGuest,
      linkKakaoCode: (code, redirectUri) => link({ provider: "KAKAO", code, redirectUri }),
      linkApple: (idToken) => link({ provider: "APPLE", idToken }),
      async changeNickname(nickname) {
        setMe(await api.patch<MyProfile>("/api/v1/users/me/nickname", { nickname }));
      },
      async changeAvatar(avatar) {
        setMe(await api.patch<MyProfile>("/api/v1/users/me/avatar", { avatar }));
      },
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
    [status, me, signIn, startAsGuest, link],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("AuthProvider 안에서만 쓸 수 있어요");
  return ctx;
}
