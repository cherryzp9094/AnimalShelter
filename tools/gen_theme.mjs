// 역할별 지정 표(ROLE_COLORS)로 Material 3 라이트/다크 ColorScheme을 만들어 Color.kt로 쓴다.
// 표에 없는 역할만 시드 색에서 나온다. 글자·경계 대비가 모자라면 쓰지 않고 종료 코드 1로 끝난다.
// 근거: docs/design/06-design-direction.md 2.2. 런타임 의존 없이 정적 값으로 둔다.
//
// 실행(저장소 루트, node_modules를 만들지 않는다):
//   npx -y -p @material/material-color-utilities@0.4.0 node tools/gen_theme.mjs
//
// 0.4.0 패키지는 일부 ESM import에 확장자(.js)가 빠져 있어 Node가 바로 읽지 못한다.
// 아래 resolve 훅이 빠진 .js만 붙인다.
import { registerHooks } from 'node:module';
import { existsSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const VERSION = '0.4.0';
const SEED = '#0A81AB';
// 역할별 지정: [라이트, 다크]
const ROLE_COLORS = {
  primary: ['#4A3124', '#FBEDDF'],
  onPrimary: ['#FFFAF3', '#231A15'],
  primaryContainer: ['#FFCB57', '#FFCB57'],
  onPrimaryContainer: ['#4A3124', '#4A3124'],
  inversePrimary: ['#FFCB57', '#4A3124'],
  secondary: ['#1A6585', '#8ECFF2'],
  secondaryContainer: ['#F6ECDD', '#3B2D24'],
  onSecondaryContainer: ['#4A3124', '#FBEDDF'],
  tertiary: ['#785E4E', '#CDB7A8'],
  onTertiary: ['#FFFAF3', '#231A15'],
  tertiaryContainer: ['#FFE1D6', '#56362B'],
  onTertiaryContainer: ['#4A3124', '#FBEDDF'],
  background: ['#FFFAF3', '#231A15'],
  onBackground: ['#4A3124', '#FBEDDF'],
  surface: ['#FFFAF3', '#231A15'],
  onSurface: ['#4A3124', '#FBEDDF'],
  surfaceVariant: ['#ECE0CE', '#524035'],
  onSurfaceVariant: ['#785E4E', '#CDB7A8'],
  surfaceTint: ['#4A3124', '#FBEDDF'],
  inverseSurface: ['#4A3124', '#FBEDDF'],
  inverseOnSurface: ['#FFFAF3', '#231A15'],
  error: ['#BA1A1A', '#FFB4AB'],
  outline: ['#785E4E', '#A8907F'],
  outlineVariant: ['#E9DCCB', '#4A3A30'],
  surfaceBright: ['#FFFAF3', '#524035'],
  surfaceDim: ['#ECE0CE', '#231A15'],
  surfaceContainerLowest: ['#FFFDFA', '#1B130F'],
  surfaceContainerLow: ['#FBF3E8', '#2C211B'],
  surfaceContainer: ['#F6ECDD', '#3B2D24'],
  surfaceContainerHigh: ['#F1E6D6', '#473830'],
  surfaceContainerHighest: ['#ECE0CE', '#524035'],
};
// 사진 위 배지: 사진 위라 두 테마가 같은 값을 쓴다. [바탕, 글자]
const BADGES = {
  noticing: ['#FFFAF3', '#4A3124'],
  closingSoon: ['#4A3124', '#FFFAF3'],
  protecting: ['#F6ECDD', '#4A3124'],
  ended: ['#6F625A', '#FFFFFF'],
};
const SURFACES = ['surface', 'surfaceContainerLow', 'surfaceContainer', 'surfaceContainerHigh', 'surfaceContainerHighest'];
// [앞, 뒤, 최소 대비]. 글자 4.5, 경계·초점 3(WCAG 1.4.3·1.4.11).
// 초점 테두리는 노란 버튼·칩에서 2dp 띄워 바탕 위에 그린다(outerFocusRing) — 노랑과의 대비는 보지 않는다.
const CONTRAST_CHECKS = [
  ...SURFACES.flatMap((bg) => [['onSurface', bg, 4.5], ['onSurfaceVariant', bg, 4.5]]),
  ['onPrimary', 'primary', 4.5],
  ['onPrimaryContainer', 'primaryContainer', 4.5],
  ['onSecondaryContainer', 'secondaryContainer', 4.5],
  ['onTertiaryContainer', 'tertiaryContainer', 4.5],
  ['inverseOnSurface', 'inverseSurface', 4.5],
  ['inversePrimary', 'inverseSurface', 4.5],
  ['error', 'surface', 4.5],
  ['primary', 'surface', 3],
  ['outline', 'surface', 3],
  ['secondary', 'surface', 3],
  ['secondary', 'surfaceContainer', 3],
];
const OUT = 'shared/src/commonMain/kotlin/com/cherryzp/animalshelter/ui/theme/Color.kt';

registerHooks({
  resolve(specifier, context, next) {
    try {
      return next(specifier, context);
    } catch (e) {
      if (e.code === 'ERR_MODULE_NOT_FOUND' && specifier.startsWith('.') && !specifier.endsWith('.js')) {
        return next(`${specifier}.js`, context);
      }
      throw e;
    }
  },
});

// npx -p 가 PATH에 넣은 임시 설치 경로에서 패키지를 찾는다.
const pkgDir = (process.env.PATH ?? '')
  .split(':')
  .filter((p) => p.endsWith('node_modules/.bin'))
  .map((p) => join(dirname(p), '@material', 'material-color-utilities'))
  .find((p) => existsSync(join(p, 'index.js')));
if (!pkgDir) {
  console.error(`@material/material-color-utilities@${VERSION}를 찾지 못했다. npx -p로 실행한다.`);
  process.exit(1);
}
const m = await import(pathToFileURL(join(pkgDir, 'index.js')).href);

// Compose Material 3 1.9.0(Jetpack 1.4.0) lightColorScheme/darkColorScheme 인자 순서
const ROLES = [
  'primary', 'onPrimary', 'primaryContainer', 'onPrimaryContainer', 'inversePrimary',
  'secondary', 'onSecondary', 'secondaryContainer', 'onSecondaryContainer',
  'tertiary', 'onTertiary', 'tertiaryContainer', 'onTertiaryContainer',
  'background', 'onBackground', 'surface', 'onSurface', 'surfaceVariant', 'onSurfaceVariant',
  'surfaceTint', 'inverseSurface', 'inverseOnSurface',
  'error', 'onError', 'errorContainer', 'onErrorContainer',
  'outline', 'outlineVariant', 'scrim',
  'surfaceBright', 'surfaceContainer', 'surfaceContainerHigh', 'surfaceContainerHighest',
  'surfaceContainerLow', 'surfaceContainerLowest', 'surfaceDim',
  'primaryFixed', 'primaryFixedDim', 'onPrimaryFixed', 'onPrimaryFixedVariant',
  'secondaryFixed', 'secondaryFixedDim', 'onSecondaryFixed', 'onSecondaryFixedVariant',
  'tertiaryFixed', 'tertiaryFixedDim', 'onTertiaryFixed', 'onTertiaryFixedVariant',
];

const hex = (argb) => (argb >>> 0).toString(16).toUpperCase().padStart(8, '0');
const roleValues = (isDark) => {
  // 스펙 2021 = Material Theme Builder·Compose Material 3 1.4 기준 톤
  const seeded = new m.SchemeTonalSpot(m.Hct.fromInt(m.argbFromHex(SEED)), isDark, 0.0, '2021');
  return Object.fromEntries(ROLES.map((role) => {
    const fixed = ROLE_COLORS[role];
    if (fixed) return [role, m.argbFromHex(fixed[isDark ? 1 : 0])];
    const dc = m.MaterialDynamicColors[role];
    if (!dc) throw new Error(`역할 없음: ${role}`);
    return [role, dc.getArgb(seeded)];
  }));
};
for (const role of Object.keys(ROLE_COLORS)) {
  if (!ROLES.includes(role)) throw new Error(`모르는 역할을 지정했다: ${role}`);
}
const light = roleValues(false);
const dark = roleValues(true);
const scheme = (values) => ROLES
  .map((role) => `    ${role} = Color(0x${hex(values[role])})`)
  .join(',\n'); // 호출부 끝 쉼표는 두지 않는다(.editorconfig)

const badgeColors = Object.entries(BADGES)
  .map(([name, [bg, fg]]) => `    ${name} = BadgeColors(
        container = Color(0x${hex(m.argbFromHex(bg))}),
        content = Color(0x${hex(m.argbFromHex(fg))})
    )`)
  .join(',\n');

// WCAG 대비(글자/배경).
const luminance = (argb) => {
  const ch = [16, 8, 0].map((sh) => {
    const c = ((argb >> sh) & 0xff) / 255;
    return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * ch[0] + 0.7152 * ch[1] + 0.0722 * ch[2];
};
const contrast = (fg, bg) => {
  const [a, b] = [luminance(fg), luminance(bg)].sort((x, y) => y - x);
  return (a + 0.05) / (b + 0.05);
};

const failures = [];
const check = (label, fg, bg, min) => {
  const ratio = contrast(fg, bg);
  const ok = ratio >= min;
  console.log(`${ok ? '통과' : '미달'} ${ratio.toFixed(2)}:1 (최소 ${min}) ${label}`);
  if (!ok) failures.push(label);
};
for (const [name, values] of [['라이트', light], ['다크', dark]]) {
  for (const [fg, bg, min] of CONTRAST_CHECKS) {
    check(`${name} ${fg} / ${bg}`, values[fg], values[bg], min);
  }
}
for (const [name, [bg, fg]] of Object.entries(BADGES)) {
  check(`배지 ${name}`, m.argbFromHex(fg), m.argbFromHex(bg), 4.5);
}
if (failures.length > 0) {
  console.error(`대비 미달 ${failures.length}건 — Color.kt를 쓰지 않았다.`);
  process.exit(1);
}

const kt = `// 생성 파일: tools/gen_theme.mjs (직접 고치지 않는다)
// 역할별 지정 표 + 나머지는 시드 ${SEED}(TonalSpot, 스펙 2021, 대비 0)
// 명령: npx -y -p @material/material-color-utilities@${VERSION} node tools/gen_theme.mjs
package com.cherryzp.animalshelter.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** 브랜드 원색. 로고 안에만 남는다(UI는 색 역할만). */
val BrandSeed = Color(0xFF${SEED.slice(1).toUpperCase()})

val LightColorScheme: ColorScheme = lightColorScheme(
${scheme(light)}
)

val DarkColorScheme: ColorScheme = darkColorScheme(
${scheme(dark)}
)

/** 사진 위 배지 색. 사진 위라 라이트·다크가 같다. */
val AppExtendedColors: ExtendedColors = ExtendedColors(
${badgeColors}
)
`;

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
writeFileSync(join(root, OUT), kt);
console.log(`썼다: ${OUT}`);
