import assert from "node:assert/strict";
import { test } from "node:test";
import { safeReturnPath } from "./returnTo.ts";

test("keeps same-site paths with query and hash", () => {
  assert.equal(safeReturnPath("/links"), "/links");
  assert.equal(safeReturnPath("/i/abc_DEF-123?join=1"), "/i/abc_DEF-123?join=1");
  assert.equal(safeReturnPath("/collections/3#top"), "/collections/3#top");
});

test("rejects empty and non-path values", () => {
  for (const p of [null, undefined, "", "links", "https://evil.com", "javascript:alert(1)", "\\evil.com"]) {
    assert.equal(safeReturnPath(p), null, String(p));
  }
});

test("rejects paths the browser resolves to another site", () => {
  for (const p of ["//evil.com", "/\\evil.com", "/\\/evil.com", "/\t/evil.com", "/\n/evil.com", "/\r\n/evil.com", "///evil.com"]) {
    assert.equal(safeReturnPath(p), null, JSON.stringify(p));
  }
});

test("normalizes dot segments instead of letting them escape", () => {
  assert.equal(safeReturnPath("/a/../links"), "/links");
  assert.equal(safeReturnPath("/%5Cevil.com"), "/%5Cevil.com");   // 인코딩된 채로는 같은 사이트 경로
});
