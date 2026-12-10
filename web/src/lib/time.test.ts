import assert from "node:assert/strict";
import { test } from "node:test";
import { burnState, expiryLabel, hostOf, isWebUrl, relativeTime } from "./time.ts";

const NOW = Date.parse("2026-10-29T00:00:00Z");
const at = (ms: number) => new Date(NOW + ms).toISOString();
const H = 3_600_000;

test("saved toast never burns", () => {
  assert.deepEqual(burnState({ saved: true, burnsAt: at(-100 * H) }, NOW), { kind: "saved" });
});

test("burns exactly at burnsAt", () => {
  assert.deepEqual(burnState({ saved: false, burnsAt: at(0) }, NOW), { kind: "burnt" });
  assert.equal(burnState({ saved: false, burnsAt: at(1) }, NOW).kind, "toasting");
});

test("countdown labels", () => {
  assert.deepEqual(burnState({ saved: false, burnsAt: at(7 * 24 * H) }, NOW),
    { kind: "toasting", soon: false, label: "7일 뒤 타요" });
  assert.deepEqual(burnState({ saved: false, burnsAt: at(2 * 24 * H + 5 * H) }, NOW),
    { kind: "toasting", soon: false, label: "2일 5시간 뒤 타요" });
  assert.deepEqual(burnState({ saved: false, burnsAt: at(5 * H + 10) }, NOW),
    { kind: "toasting", soon: true, label: "5시간 뒤 타요" });
  assert.deepEqual(burnState({ saved: false, burnsAt: at(10 * 60_000) }, NOW),
    { kind: "toasting", soon: true, label: "곧 타요" });
});

test("relative time and host", () => {
  assert.equal(relativeTime(at(-30_000), NOW), "방금");
  assert.equal(relativeTime(at(-3 * H), NOW), "3시간 전");
  assert.equal(relativeTime(at(-30 * H), NOW), "어제");
  assert.equal(hostOf("https://www.example.com/a?b=1"), "example.com");
  assert.equal(hostOf("not a url"), "not a url");
});

test("only http(s) links are openable", () => {
  assert.equal(isWebUrl("https://example.com"), true);
  assert.equal(isWebUrl("http://example.com"), true);
  assert.equal(isWebUrl("javascript:alert(1)"), false);
  assert.equal(isWebUrl("JaVaScRiPt:alert(1)"), false);
  assert.equal(isWebUrl("data:text/html,<script>alert(1)</script>"), false);
  assert.equal(isWebUrl("not a url"), false);
});

test("invite expiry label", () => {
  assert.equal(expiryLabel(at(7 * 24 * H), NOW), "7일 뒤 만료");
  assert.equal(expiryLabel(at(24 * H + 1), NOW), "1일 뒤 만료");
  assert.equal(expiryLabel(at(5 * H + 10), NOW), "5시간 뒤 만료");
  assert.equal(expiryLabel(at(30 * 60_000), NOW), "곧 만료");
  assert.equal(expiryLabel(at(0), NOW), "만료됨");
});
