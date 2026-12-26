// 배포 전 단계: 웹 배포본의 wasm·글꼴을 brotli 최고 단계로 줄여 옆에 `.br`로 둔다(Cloudflare의 즉석 압축보다 25% 작다).
// 웹을 다시 빌드한 뒤 `npm run compress`. 빠뜨려도 Worker가 원본을 내므로 앱은 열린다.
import { readdirSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { join, relative } from "node:path";
import { fileURLToPath } from "node:url";
import { brotliCompressSync, constants } from "node:zlib";
import { isBigAsset } from "./lib.js";

const root = fileURLToPath(new URL("../webApp/build/dist/wasmJs/productionExecutable", import.meta.url));
const files = readdirSync(root, { recursive: true, withFileTypes: true })
  .filter((entry) => entry.isFile())
  .map((entry) => join(entry.parentPath, entry.name));

for (const file of files.filter((name) => name.endsWith(".br"))) rmSync(file);
for (const file of files.filter((name) => isBigAsset(`/${relative(root, name)}`))) {
  const source = readFileSync(file);
  const packed = brotliCompressSync(source, {
    params: {
      [constants.BROTLI_PARAM_QUALITY]: constants.BROTLI_MAX_QUALITY,
      [constants.BROTLI_PARAM_LGWIN]: constants.BROTLI_MAX_WINDOW_BITS,
      [constants.BROTLI_PARAM_SIZE_HINT]: source.length,
    },
  });
  writeFileSync(`${file}.br`, packed);
  console.log(`${relative(root, file)}: ${source.length} → ${packed.length}`);
}
