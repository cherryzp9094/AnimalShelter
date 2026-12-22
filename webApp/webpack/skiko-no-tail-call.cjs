// Safari 27.2(iOS·macOS) WebKit 버그 329421 우회: wasm이 부른 strict JS 함수가 wasm export를 꼬리 호출하면,
// 최적화된 뒤 f32·f64 인자 0·1이 NaN으로 넘어간다. Skiko 연결 코드(skiko.mjs)의 래퍼
//   export let X = (...a) => (X = loadedWasm._["X"])(...a)
// 가 정확히 그 모양이라 Compose가 NaN 크기로 그려 흰 화면이 된다(CMP-10986).
// 호출을 try 안의 return으로 옮기면 꼬리 호출이 아니다. WebKit 수정판이 퍼지면 이 파일과
// webpack.config.d/skiko-no-tail-call.js를 지운다.
const WRAPPER = /^(export let ([A-Za-z0-9_$]+) = \(\.\.\.a\) => )(\(\2 = loadedWasm\._\["\2"\]\)\(\.\.\.a\))[ \t]*$/gm;

module.exports = function skikoNoTailCall(source) {
  let count = 0;
  const out = source.replace(WRAPPER, (_, head, _name, call) => {
    count++;
    return `${head}{ try { return ${call} } catch (e) { throw e } }`;
  });
  if (count === 0) {
    throw new Error(`skiko-no-tail-call: ${this.resourcePath}에서 래퍼를 하나도 찾지 못했다 — Skiko 연결 코드 모양이 바뀌었다`);
  }
  if (/\(\.\.\.a\) => \([A-Za-z0-9_$]+ = loadedWasm\._/.test(out)) {
    throw new Error(`skiko-no-tail-call: ${this.resourcePath}에 꼬리 호출 래퍼가 남았다`);
  }
  return out;
};
