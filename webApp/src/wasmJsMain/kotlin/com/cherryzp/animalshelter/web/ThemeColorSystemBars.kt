@file:OptIn(ExperimentalWasmJsInterop::class)

package com.cherryzp.animalshelter.web

import com.cherryzp.animalshelter.ui.common.SystemBarsHook

// 브라우저 테마 색 메타를 하나로 바꾼다. 셸 index.html의 로딩용은 시스템 테마별로 둘이라, 설정 테마가 다르면 틀린다.
@JsFun(
    "(color) => { " +
        "const metas = [...document.querySelectorAll('meta[name=\"theme-color\"]')]; " +
        "const meta = metas.shift() || " +
        "document.head.appendChild(document.createElement('meta')); " +
        "metas.forEach((other) => other.remove()); " +
        "meta.removeAttribute('media'); meta.name = 'theme-color'; meta.content = color; }"
)
private external fun setThemeColorMeta(color: String)

/** DESIGN.md `background`(라이트). */
private const val LIGHT_BACKGROUND = "#FFFAF3"

/** DESIGN.md `dark-background` — 검은 사진 뷰어와도 가깝다. */
private const val DARK_BACKGROUND = "#231A15"

/**
 * 웹의 [SystemBarsHook](4a 검토 F5): 시스템 바 대신 브라우저 테마 색(`<meta name="theme-color">`)을 앱 바탕에 맞춘다.
 * 로딩 중에는 셸이 시스템 테마의 바탕색을 두고, 앱이 뜨면 밝은 아이콘(다크 테마·사진 뷰어)이면 다크 바탕, 아니면 라이트 바탕.
 */
object ThemeColorSystemBars : SystemBarsHook {
    override fun setLightIcons(lightIcons: Boolean) =
        setThemeColorMeta(if (lightIcons) DARK_BACKGROUND else LIGHT_BACKGROUND)
}
