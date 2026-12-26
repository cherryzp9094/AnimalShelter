// /api 저장분 다루기: 새것이면 그대로, 지났으면 업스트림을 부르되 늦거나 실패하면 지난 것을 먼저 낸다.
// 공공데이터 서버는 가끔 수십 초씩 답이 없다 — 그동안 빈 화면을 보이지 않으려는 것이다.
// I/O(cache·load·시계·기다림)는 worker.js가 넘긴다.

/** 지난 저장분이 있을 때 업스트림을 기다리는 시간. 평소 응답은 2~3초다. */
export const STALE_WAIT_MS = 4000;
/** 저장한 시각(밀리초). */
export const STORED_AT = "X-Relay-Stored-At";

/**
 * [load]는 `{ status, body, cacheable }`을 주고 던지지 않는다.
 * @returns `{ status, body, state }` — state는 HIT(새것)·MISS(업스트림, load가 다른 이름을 주면 그것)·STALE(지난 저장분)
 */
export async function serve({ cacheKey, ttl, staleTtl, contentType }, { cache, load, now, sleep, waitUntil }) {
  const saved = await cache.match(cacheKey);
  const isFresh = saved && ageSeconds(saved, now()) < ttl;
  if (isFresh) return { status: saved.status, body: await saved.text(), state: "HIT" };

  const refreshed = load().then((result) => {
    if (result.cacheable) {
      waitUntil(cache.put(cacheKey, new Response(result.body, {
        headers: {
          "Content-Type": contentType,
          "Cache-Control": `public, max-age=${staleTtl}`,
          [STORED_AT]: String(now()),
        },
      })));
    }
    return result;
  });
  if (!saved) return miss(await refreshed);

  const inTime = await Promise.race([refreshed, sleep(STALE_WAIT_MS)]);
  if (inTime?.cacheable) return miss(inTime);
  // 늦은 응답도 끝까지 받아 다음 사람에게 쓴다
  waitUntil(refreshed);
  return { status: saved.status, body: await saved.text(), state: "STALE" };
}

const miss = ({ status, body, state = "MISS" }) => ({ status, body, state });

/** 시각이 없는 옛 저장분은 새것으로 본다(그때의 max-age로 스스로 사라진다). */
function ageSeconds(saved, nowMillis) {
  const storedAt = Number(saved.headers.get(STORED_AT));
  return storedAt ? (nowMillis - storedAt) / 1000 : 0;
}
