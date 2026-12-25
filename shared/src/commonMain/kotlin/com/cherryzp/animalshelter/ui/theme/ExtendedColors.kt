package com.cherryzp.animalshelter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** 배지 하나의 바탕과 글자. */
@Immutable
data class BadgeColors(val container: Color, val content: Color)

/**
 * M3 색 역할 밖의 확장 색: 사진 위 상태 배지. 값은 `tools/gen_theme.mjs`가 `Color.kt`에 만든다([AppExtendedColors]).
 */
@Immutable
data class ExtendedColors(
    /** 공고중(D-4 이상). */
    val noticing: BadgeColors,
    /** 마감 임박(D-3 이하, 오늘 마감). */
    val closingSoon: BadgeColors,
    /** 보호중. */
    val protecting: BadgeColors,
    /** 종료·상태 미상. */
    val ended: BadgeColors,
)

/** 테마가 제공하는 확장 색. 라이트·다크가 같다. */
val LocalExtendedColors = staticCompositionLocalOf { AppExtendedColors }

/** `MaterialTheme.extendedColors.closingSoon`처럼 쓴다. */
val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current
