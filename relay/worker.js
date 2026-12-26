// AnimalShelter 중계 Worker: 정적 웹 앱 + /api(공공데이터) + /img(사진) + /a/{id}(공유 미리보기) + assetlinks.
// 규약: docs/design/02-data.md 7절. 순수 함수는 lib.js, /img 흐름(5c 변환·되돌아가기)은 image.js.
// 주의: 업스트림 URL에는 serviceKey가 들어 있다 — console.log에 URL·env·업스트림 응답을 쓰지 않는다.
import assetLinks from "./assetlinks.json";
import * as image from "./image.js";
import * as lib from "./lib.js";
import * as stale from "./stale.js";

const TIMEOUT_MS = 20000;
const JSON_TYPE = "application/json; charset=utf-8";
/** 사진 변환 제한 시간(5c — 브리핑 1.2 (d) 3). */
const TRANSFORM_TIMEOUT_MS = 10000;
/** isolate 하나의 사진 변환 상태(9422 뒤 쉬는 시각 — 브리핑 F6·F7). */
const imageState = { quotaUntil: 0 };
/** 공공데이터 하루 한도(코드 22)를 넘긴 뒤 업스트림을 쉬는 시간. 자정에 풀리므로 길게 잡지 않는다. */
const API_QUOTA_REST_MS = 10 * 60 * 1000;
/**
 * isolate 하나의 한도 초과 상태: 서비스 → 쉬는 시각과 그때 받은 응답(앱은 이 본문으로 "내일 다시"를 안내한다).
 * 하루 한도는 서비스마다 따로라, 하나가 막혀도 다른 서비스는 계속 부른다.
 */
const quotaRests = new Map();
/** 공유 미리보기가 조회하는 서비스. */
const ANIMAL_SERVICE = "abandonmentPublicService_v2";

export default {
  async fetch(request, env, ctx) {
    let response;
    try {
      response = await route(request, env, ctx);
    } catch {
      // 예외 메시지에는 URL이 들어 있을 수 있어 버린다.
      response = jsonResponse(502, { relayError: "upstream" });
    }
    return withSecurityHeaders(response);
  },
};

/** H5: nosniff 등(lib.SECURITY_HEADERS). 이미 있으면 두고, 바꿀 수 없는 응답(정적 자산)은 복사해 붙인다. */
function withSecurityHeaders(response) {
  const missing = Object.entries(lib.SECURITY_HEADERS).filter(([name]) => !response.headers.has(name));
  if (missing.length === 0) return response;
  const headers = new Headers(response.headers);
  for (const [name, value] of missing) headers.set(name, value);
  // 이미 줄인 본문(.br)은 그대로 — 표시가 없으면 한 번 더 줄인다
  const encodeBody = headers.get("Content-Encoding") === "br" ? "manual" : "automatic";
  return new Response(response.body, { status: response.status, headers, encodeBody });
}

async function route(request, env, ctx) {
  const url = new URL(request.url);
  const path = url.pathname;
  const corsPath = path.startsWith("/api/") || path.startsWith("/img/");

  if (request.method === "OPTIONS" && corsPath) return preflight(request, env);
  if (request.method !== "GET" && request.method !== "HEAD") {
    return new Response(null, { status: 405, headers: { Allow: corsPath ? "GET, HEAD, OPTIONS" : "GET, HEAD" } });
  }

  if (corsPath) {
    const origin = request.headers.get("Origin");
    if (lib.corsDecision(origin, request.url, env.ALLOWED_ORIGINS) === "deny") {
      return jsonResponse(403, { relayError: "origin" });
    }
    const limiter = path.startsWith("/api/") ? env.API_LIMIT : env.IMG_LIMIT;
    if (await isLimited(limiter, request)) return withCors(tooManyRequests(), origin);
    const head = request.method === "HEAD";
    const response = path.startsWith("/api/")
      ? await handleApi(url, env, ctx, head)
      : await image.handleImage(url, request.method, env, ctx, {
        fetch: (input, init) => fetch(input, init),
        cache: caches.default,
        state: imageState,
        now: () => Date.now(),
        transformTimeoutMs: TRANSFORM_TIMEOUT_MS,
      });
    return withCors(response, origin);
  }
  if (path.startsWith("/a/")) {
    // 한도를 넘어도 화면은 연다 — 통신사 공용 주소로 같은 링크를 여는 사람들이 막히면 안 된다. 조회만 건너뛴다.
    const canLookup = !(await isLimited(env.SHARE_LIMIT, request));
    return handleShare(request, url, env, ctx, canLookup);
  }
  if (path === "/.well-known/assetlinks.json") {
    return new Response(JSON.stringify(assetLinks), {
      headers: { "Content-Type": "application/json", "Cache-Control": "public, max-age=3600" },
    });
  }
  if (path.startsWith("/.well-known/")) return new Response("Not Found", { status: 404 });
  if (lib.isBigAsset(path)) return handleBigAsset(request, url, env);
  return env.ASSETS.fetch(request);
}

/**
 * wasm·글꼴: 배포 전에 최고 단계로 줄여 둔 `.br`이 있으면 그것을, 없거나 받을 수 없으면 원본을 낸다.
 * 없는 자산은 index.html로 답하므로(single-page-application) 형식으로 가린다.
 */
async function handleBigAsset(request, url, env) {
  const cacheControl = lib.bigAssetCacheControl(url.pathname);
  if (lib.acceptsBrotli(request) && !request.headers.has("Range")) {
    const packed = await env.ASSETS.fetch(new Request(`${url.origin}${url.pathname}.br`, request));
    const isPage = (packed.headers.get("Content-Type") ?? "").includes("text/html");
    if (packed.status === 304 || (packed.status === 200 && !isPage)) {
      const headers = new Headers(packed.headers);
      headers.set("Content-Type", lib.bigAssetType(url.pathname));
      headers.set("Cache-Control", cacheControl);
      headers.set("Vary", "Accept-Encoding");
      if (packed.status === 304) return new Response(null, { status: 304, headers });
      headers.set("Content-Encoding", "br");
      return new Response(packed.body, { headers, encodeBody: "manual" });
    }
  }
  const original = await env.ASSETS.fetch(request);
  if (!original.ok || (original.headers.get("Content-Type") ?? "").includes("text/html")) return original;
  const headers = new Headers(original.headers);
  headers.set("Cache-Control", cacheControl);
  return new Response(original.body, { status: original.status, headers });
}

/**
 * 한 주소가 1분 한도를 넘었는지(wrangler.toml `ratelimits`). 바인딩이 없거나 고장 나면 막지 않는다 —
 * 조회가 먼저다. 셈은 Cloudflare가 데이터센터마다 따로 하는 어림값이다. 주소는 저장하거나 기록하지 않는다.
 */
async function isLimited(limiter, request) {
  const key = request.headers.get("CF-Connecting-IP");
  if (!limiter || !key) return false;
  try {
    return !(await limiter.limit({ key })).success;
  } catch {
    return false;
  }
}

function tooManyRequests() {
  const response = jsonResponse(429, { relayError: "rate" });
  response.headers.set("Retry-After", "60");
  return response;
}

async function handleApi(url, env, ctx, head) {
  const route = lib.parseApiPath(url.pathname);
  if (!route) return jsonResponse(404, { relayError: "route" });
  const query = lib.validateQuery(route.service, route.operation, url.searchParams);
  if (query.error) return jsonResponse(400, { relayError: query.error });
  if (!env.SERVICE_KEY) return jsonResponse(500, { relayError: "config" });
  // HEAD는 업스트림·캐시를 보지 않는다(R1 — 미리보기 봇·점검 도구가 한도를 쓰지 않게)
  if (head) return new Response(null, { headers: lib.headHeaders("api") });

  const ttl = lib.CACHE_TTL_SECONDS[route.operation];
  const load = () => loadApi(route, query.params, env);
  if (!ttl) {
    const { status, body } = await load();
    return apiResponse(status, body, "BYPASS");
  }
  const { status, body, state } = await stale.serve(
    {
      cacheKey: new Request(lib.cacheKeyUrl(url.origin, route.service, route.operation, query.params)),
      ttl,
      staleTtl: lib.staleTtlSeconds(route.operation),
      contentType: JSON_TYPE,
    },
    {
      cache: caches.default,
      load,
      now: () => Date.now(),
      sleep: (ms) => new Promise((resolve) => setTimeout(resolve, ms)),
      waitUntil: (promise) => ctx.waitUntil(promise),
    },
  );
  return apiResponse(status, body, state);
}

/** 업스트림 한 번. 던지지 않는다(예외 메시지에는 URL=키가 있을 수 있다). */
async function loadApi(route, params, env) {
  const rest = quotaRest(route.service);
  if (rest) return { status: rest.status, body: rest.body, cacheable: false, state: "QUOTA" };
  try {
    const upstream = await fetch(lib.buildUpstreamUrl(route.service, route.operation, params, env.SERVICE_KEY), {
      headers: { Accept: "application/json" },
      signal: AbortSignal.timeout(TIMEOUT_MS),
    });
    const body = lib.stripOwnerNames(await upstream.text());
    restIfQuotaExceeded(route.service, upstream.status, body);
    return { status: upstream.status, body, cacheable: lib.shouldCache(upstream.status, body, route.operation) };
  } catch {
    return { status: 502, body: JSON.stringify({ relayError: "upstream" }), cacheable: false };
  }
}

/** 한도 초과 응답이면 기억하고 잠시 업스트림을 부르지 않는다. */
function restIfQuotaExceeded(service, status, body) {
  if (!lib.isQuotaExceeded(body)) return;
  quotaRests.set(service, { until: Date.now() + API_QUOTA_REST_MS, status, body });
}

/** 이 서비스가 쉬는 중이면 그때 받은 응답, 아니면 null. */
function quotaRest(service) {
  const rest = quotaRests.get(service);
  return rest && rest.until > Date.now() ? rest : null;
}

async function handleShare(request, url, env, ctx, canLookup) {
  const desertionNo = lib.parseShareId(url.pathname);
  // 옮겨 적다 잘린 링크로 온 사람이 막다른 화면을 보지 않게 첫 화면으로 보낸다
  if (!desertionNo) return new Response(null, { status: 302, headers: { Location: "/", "Cache-Control": "no-store" } });
  // HEAD는 조회하지 않는다(R1)
  if (request.method === "HEAD") return new Response(null, { headers: lib.headHeaders("share") });

  // 조회 결과(요약 JSON)만 1시간 캐시한다. HTML은 요청마다 조립한다(D14).
  const cacheKey = new Request(`${url.origin}/__share/${desertionNo}`);
  let summary = null;
  let cacheState = "MISS";
  const hit = await caches.default.match(cacheKey);
  if (hit) {
    summary = await hit.json();
    cacheState = "HIT";
  } else if (canLookup) {
    const result = await lookupAnimal(desertionNo, env);
    if (!result.error) {
      summary = result.item ? lib.summarize(result.item) : { found: false };
      const stored = new Response(JSON.stringify(summary), {
        headers: { "Content-Type": JSON_TYPE, "Cache-Control": "public, max-age=3600" },
      });
      ctx.waitUntil(caches.default.put(cacheKey, stored));
    }
  }

  const index = await env.ASSETS.fetch(new Request(new URL("/", request.url)));
  const html = await index.text();
  const todayIso = lib.kstToday(new Date());
  const meta = lib.shareMeta(summary, { origin: url.origin, desertionNo, todayIso });
  return new Response(lib.injectOg(html, meta, desertionNo), {
    headers: {
      "Content-Type": "text/html; charset=utf-8",
      // 조회하지 못한 기본 미리보기는 저장하지 않는다 — 한 시간 동안 이름 없는 미리보기가 남는다
      "Cache-Control": summary ? "public, max-age=3600" : "no-store",
      "X-Relay-Cache": cacheState,
    },
  });
}

/** 재조회 창 규칙으로 최대 3회. { item } | { item: null }(0건) | { error: true }(업스트림 실패, 캐시 안 함). */
async function lookupAnimal(desertionNo, env) {
  if (!env.SERVICE_KEY || quotaRest(ANIMAL_SERVICE)) return { error: true };
  const thisYear = Number(lib.kstToday(new Date()).slice(0, 4));
  if (!lib.isPlausibleDesertionNo(desertionNo, thisYear)) return { item: null };
  for (const window of lib.lookupWindows(desertionNo, thisYear)) {
    const params = [["desertion_no", desertionNo], ["numOfRows", "1"], ["pageNo", "1"]];
    if (window) params.push(["bgnde", window[0]], ["endde", window[1]]);
    let json;
    try {
      const upstream = await fetch(
        lib.buildUpstreamUrl(ANIMAL_SERVICE, "abandonmentPublic_v2", params, env.SERVICE_KEY),
        { headers: { Accept: "application/json" }, signal: AbortSignal.timeout(TIMEOUT_MS) },
      );
      const text = await upstream.text();
      restIfQuotaExceeded(ANIMAL_SERVICE, upstream.status, text);
      if (upstream.status !== 200) return { error: true };
      json = JSON.parse(text);
    } catch {
      return { error: true };
    }
    if (json?.response?.header?.resultCode !== "00") return { error: true };
    const item = lib.itemsOf(json).find((it) => it?.desertionNo === desertionNo);
    if (item) return { item };
  }
  return { item: null };
}

function apiResponse(status, body, cacheState) {
  return new Response(body, {
    status,
    headers: { "Content-Type": JSON_TYPE, "Cache-Control": "no-store", "X-Relay-Cache": cacheState },
  });
}

function jsonResponse(status, value) {
  return new Response(JSON.stringify(value), {
    status,
    headers: { "Content-Type": JSON_TYPE, "Cache-Control": "no-store" },
  });
}

function withCors(response, origin) {
  if (!origin) return response;
  const headers = new Headers(response.headers);
  headers.set("Access-Control-Allow-Origin", origin);
  headers.set("Access-Control-Expose-Headers", lib.EXPOSE_HEADERS);
  headers.append("Vary", "Origin");
  return new Response(response.body, { status: response.status, headers });
}

function preflight(request, env) {
  const origin = request.headers.get("Origin");
  if (!origin || lib.corsDecision(origin, request.url, env.ALLOWED_ORIGINS) !== "allow") {
    return jsonResponse(403, { relayError: "origin" });
  }
  const headers = {
    "Access-Control-Allow-Origin": origin,
    "Access-Control-Allow-Methods": "GET, OPTIONS",
    "Access-Control-Max-Age": "3600",
    Vary: "Origin",
  };
  const requested = request.headers.get("Access-Control-Request-Headers");
  if (requested) headers["Access-Control-Allow-Headers"] = requested;
  return new Response(null, { status: 204, headers });
}
