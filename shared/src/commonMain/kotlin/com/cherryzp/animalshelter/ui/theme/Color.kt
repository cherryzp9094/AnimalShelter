// 생성 파일: tools/gen_theme.mjs (직접 고치지 않는다)
// 역할별 지정 표 + 나머지는 시드 #0A81AB(TonalSpot, 스펙 2021, 대비 0)
// 명령: npx -y -p @material/material-color-utilities@0.4.0 node tools/gen_theme.mjs
package com.cherryzp.animalshelter.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** 브랜드 원색. 로고 안에만 남는다(UI는 색 역할만). */
val BrandSeed = Color(0xFF0A81AB)

val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF4A3124),
    onPrimary = Color(0xFFFFFAF3),
    primaryContainer = Color(0xFFFFCB57),
    onPrimaryContainer = Color(0xFF4A3124),
    inversePrimary = Color(0xFFFFCB57),
    secondary = Color(0xFF1A6585),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF6ECDD),
    onSecondaryContainer = Color(0xFF4A3124),
    tertiary = Color(0xFF785E4E),
    onTertiary = Color(0xFFFFFAF3),
    tertiaryContainer = Color(0xFFFFE1D6),
    onTertiaryContainer = Color(0xFF4A3124),
    background = Color(0xFFFFFAF3),
    onBackground = Color(0xFF4A3124),
    surface = Color(0xFFFFFAF3),
    onSurface = Color(0xFF4A3124),
    surfaceVariant = Color(0xFFECE0CE),
    onSurfaceVariant = Color(0xFF785E4E),
    surfaceTint = Color(0xFF4A3124),
    inverseSurface = Color(0xFF4A3124),
    inverseOnSurface = Color(0xFFFFFAF3),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF785E4E),
    outlineVariant = Color(0xFFE9DCCB),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFAF3),
    surfaceContainer = Color(0xFFF6ECDD),
    surfaceContainerHigh = Color(0xFFF1E6D6),
    surfaceContainerHighest = Color(0xFFECE0CE),
    surfaceContainerLow = Color(0xFFFBF3E8),
    surfaceContainerLowest = Color(0xFFFFFDFA),
    surfaceDim = Color(0xFFECE0CE),
    primaryFixed = Color(0xFFC2E8FF),
    primaryFixedDim = Color(0xFF8ECFF2),
    onPrimaryFixed = Color(0xFF001E2C),
    onPrimaryFixedVariant = Color(0xFF004D68),
    secondaryFixed = Color(0xFFD1E5F3),
    secondaryFixedDim = Color(0xFFB5C9D7),
    onSecondaryFixed = Color(0xFF091E28),
    onSecondaryFixedVariant = Color(0xFF364954),
    tertiaryFixed = Color(0xFFE5DEFF),
    tertiaryFixedDim = Color(0xFFC9C1EA),
    onTertiaryFixed = Color(0xFF1C1736),
    onTertiaryFixedVariant = Color(0xFF484364)
)

val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFFBEDDF),
    onPrimary = Color(0xFF231A15),
    primaryContainer = Color(0xFFFFCB57),
    onPrimaryContainer = Color(0xFF4A3124),
    inversePrimary = Color(0xFF4A3124),
    secondary = Color(0xFF8ECFF2),
    onSecondary = Color(0xFF20333D),
    secondaryContainer = Color(0xFF3B2D24),
    onSecondaryContainer = Color(0xFFFBEDDF),
    tertiary = Color(0xFFCDB7A8),
    onTertiary = Color(0xFF231A15),
    tertiaryContainer = Color(0xFF56362B),
    onTertiaryContainer = Color(0xFFFBEDDF),
    background = Color(0xFF231A15),
    onBackground = Color(0xFFFBEDDF),
    surface = Color(0xFF231A15),
    onSurface = Color(0xFFFBEDDF),
    surfaceVariant = Color(0xFF524035),
    onSurfaceVariant = Color(0xFFCDB7A8),
    surfaceTint = Color(0xFFFBEDDF),
    inverseSurface = Color(0xFFFBEDDF),
    inverseOnSurface = Color(0xFF231A15),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFFA8907F),
    outlineVariant = Color(0xFF4A3A30),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF524035),
    surfaceContainer = Color(0xFF3B2D24),
    surfaceContainerHigh = Color(0xFF473830),
    surfaceContainerHighest = Color(0xFF524035),
    surfaceContainerLow = Color(0xFF2C211B),
    surfaceContainerLowest = Color(0xFF1B130F),
    surfaceDim = Color(0xFF231A15),
    primaryFixed = Color(0xFFC2E8FF),
    primaryFixedDim = Color(0xFF8ECFF2),
    onPrimaryFixed = Color(0xFF001E2C),
    onPrimaryFixedVariant = Color(0xFF004D68),
    secondaryFixed = Color(0xFFD1E5F3),
    secondaryFixedDim = Color(0xFFB5C9D7),
    onSecondaryFixed = Color(0xFF091E28),
    onSecondaryFixedVariant = Color(0xFF364954),
    tertiaryFixed = Color(0xFFE5DEFF),
    tertiaryFixedDim = Color(0xFFC9C1EA),
    onTertiaryFixed = Color(0xFF1C1736),
    onTertiaryFixedVariant = Color(0xFF484364)
)

/** 사진 위 배지 색. 사진 위라 라이트·다크가 같다. */
val AppExtendedColors: ExtendedColors = ExtendedColors(
    noticing = BadgeColors(
        container = Color(0xFFFFFAF3),
        content = Color(0xFF4A3124)
    ),
    closingSoon = BadgeColors(
        container = Color(0xFF4A3124),
        content = Color(0xFFFFFAF3)
    ),
    protecting = BadgeColors(
        container = Color(0xFFF6ECDD),
        content = Color(0xFF4A3124)
    ),
    ended = BadgeColors(
        container = Color(0xFF6F625A),
        content = Color(0xFFFFFFFF)
    )
)
