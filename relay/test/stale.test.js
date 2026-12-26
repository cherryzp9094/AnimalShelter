import assert from "node:assert/strict";
import { test } from "node:test";
import * as stale from "../stale.js";

const options = { cacheKey: "k", ttl: 60, staleTtl: 1800, contentType: "application/json" };
const ok = (body) => ({ status: 200, body, cacheable: true });

function fakes({ load, sleep = () => new Promise(() => {}) }) {
  const saved = new Map();
  const waits = [];
  const io = {
    time: 1_000_000,
    calls: 0,
    waits,
    saved,
    cache: {
      match: async (key) => saved.get(key)?.clone(),
      put: async (key, response) => void saved.set(key, response),
    },
    load: () => { io.calls++; return load(io.calls); },
    now: () => io.time,
    sleep,
    waitUntil: (promise) => waits.push(promise),
  };
  return io;
}

test("처음은 MISS, ttl 안은 업스트림 없이 HIT", async () => {
  const io = fakes({ load: async (n) => ok(`v${n}`) });
  assert.deepEqual(await stale.serve(options, io), { status: 200, body: "v1", state: "MISS" });
  io.time += 59_000;
  assert.deepEqual(await stale.serve(options, io), { status: 200, body: "v1", state: "HIT" });
  assert.equal(io.calls, 1);
  assert.equal(io.saved.get("k").headers.get("Cache-Control"), "public, max-age=1800");
});

test("ttl이 지나고 업스트림이 제때 답하면 새것", async () => {
  const io = fakes({ load: async (n) => ok(`v${n}`) });
  await stale.serve(options, io);
  io.time += 61_000;
  assert.deepEqual(await stale.serve(options, io), { status: 200, body: "v2", state: "MISS" });
});

test("업스트림이 늦으면 지난 저장분을 내고, 늦은 응답은 다음 사람에게", async () => {
  let finish;
  const io = fakes({
    load: (n) => (n === 1 ? Promise.resolve(ok("v1")) : new Promise((resolve) => { finish = resolve; })),
    sleep: async (ms) => assert.equal(ms, stale.STALE_WAIT_MS),
  });
  await stale.serve(options, io);
  io.time += 61_000;
  assert.deepEqual(await stale.serve(options, io), { status: 200, body: "v1", state: "STALE" });
  finish(ok("v2"));
  await Promise.all(io.waits);
  assert.deepEqual(await stale.serve(options, io), { status: 200, body: "v2", state: "HIT" });
});

test("업스트림이 실패하면 지난 저장분, 실패는 저장하지 않는다", async () => {
  const io = fakes({ load: async (n) => (n === 1 ? ok("v1") : { status: 502, body: "x", cacheable: false }) });
  await stale.serve(options, io);
  io.time += 61_000;
  assert.equal((await stale.serve(options, io)).state, "STALE");
  assert.equal(await io.saved.get("k").clone().text(), "v1");
});

test("저장분이 없으면 실패를 그대로 전한다", async () => {
  const io = fakes({ load: async () => ({ status: 502, body: "x", cacheable: false }) });
  assert.deepEqual(await stale.serve(options, io), { status: 502, body: "x", state: "MISS" });
  assert.equal(io.saved.size, 0);
});

test("시각이 없는 옛 저장분은 새것으로 본다", async () => {
  const io = fakes({ load: async () => ok("new") });
  io.saved.set("k", new Response("old"));
  assert.equal((await stale.serve(options, io)).state, "HIT");
});
