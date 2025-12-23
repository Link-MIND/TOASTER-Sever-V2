import assert from "node:assert/strict";
import { test } from "node:test";
import { ApiError, createApiClient } from "./api.ts";

type Call = { path: string; method: string; auth: string | undefined };

function fakeServer(validToken: string) {
  const calls: Call[] = [];
  let reissues = 0;
  const impl = (async (input: RequestInfo | URL, init?: RequestInit) => {
    const path = String(input);
    const headers = (init?.headers ?? {}) as Record<string, string>;
    calls.push({ path, method: init?.method ?? "GET", auth: headers.Authorization });
    if (path === "/api/v1/auth/web/reissue") {
      reissues++;
      await new Promise((r) => setTimeout(r, 5));
      return Response.json({ accessToken: validToken });
    }
    if (headers.Authorization !== `Bearer ${validToken}`) {
      return Response.json({ status: 401, code: "UNAUTHORIZED" }, { status: 401 });
    }
    if (path === "/api/v1/missing") {
      return Response.json({ status: 404, code: "LINK_NOT_FOUND", detail: "링크를 찾을 수 없습니다." }, { status: 404 });
    }
    if (init?.method === "DELETE") {
      return new Response(null, { status: 204 });
    }
    return Response.json({ ok: true, path });
  }) as typeof fetch;
  return { impl, calls, reissues: () => reissues };
}

test("401 triggers one cookie reissue then retries with the new token", async () => {
  const server = fakeServer("fresh");
  const client = createApiClient(server.impl);

  const result = await client.get<{ ok: boolean }>("/api/v1/links");

  assert.deepEqual(result, { ok: true, path: "/api/v1/links" });
  assert.equal(client.getAccessToken(), "fresh");
  assert.deepEqual(server.calls.map((c) => c.path), ["/api/v1/links", "/api/v1/auth/web/reissue", "/api/v1/links"]);
});

test("concurrent 401s share a single reissue (refresh token rotates)", async () => {
  const server = fakeServer("fresh");
  const client = createApiClient(server.impl);

  await Promise.all([client.get("/api/v1/a"), client.get("/api/v1/b"), client.get("/api/v1/c")]);

  assert.equal(server.reissues(), 1);
});

test("problem detail becomes ApiError with server code; 204 resolves undefined", async () => {
  const server = fakeServer("t");
  const client = createApiClient(server.impl);
  client.setAccessToken("t");

  await assert.rejects(client.get("/api/v1/missing"), (e: unknown) =>
    e instanceof ApiError && e.status === 404 && e.code === "LINK_NOT_FOUND" && e.message === "링크를 찾을 수 없습니다.");
  assert.equal(await client.delete("/api/v1/links/1"), undefined);
});

test("failed reissue clears the token and notifies listeners", async () => {
  const impl = (async () => Response.json({ status: 401 }, { status: 401 })) as typeof fetch;
  const client = createApiClient(impl);
  client.setAccessToken("stale");
  const seen: (string | null)[] = [];
  client.onTokenChange((t) => seen.push(t));

  await assert.rejects(client.get("/api/v1/links"), ApiError);

  assert.equal(client.getAccessToken(), null);
  assert.deepEqual(seen, [null]);
});
