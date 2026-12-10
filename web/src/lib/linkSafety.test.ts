import assert from "node:assert/strict";
import { test } from "node:test";
import { linkHost } from "./linkSafety.ts";

test("실제 도메인을 보여준다 (www 는 뗀다)", () => {
  assert.deepEqual(linkHost("https://www.naver.com/a?b=1"), { host: "naver.com", warning: null });
});

test("다른 나라 글자로 흉내 낸 도메인은 punycode 와 경고", () => {
  const r = linkHost("https://nаver.com/login"); // а = 키릴 문자
  assert.equal(r.host, "xn--nver-53d.com");
  assert.ok(r.warning);
});

test("IP 주소 링크는 경고", () => {
  assert.ok(linkHost("http://1.2.3.4/login").warning);
});
