package com.cherryzp.animalshelter.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.pretendard_regular
import com.cherryzp.animalshelter.resources.pretendard_semibold
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

/** 숫자 폭 고정(D-day·마리 수·날짜·체중·전화, 06 3.3). `TextStyle(fontFeatureSettings = TABULAR_NUMBERS)`. */
const val TABULAR_NUMBERS = "tnum"

/**
 * Pretendard(OFL, 공식 릴리스 v1.3.9 OTF). Regular = W400, SemiBold = W600이고 M3 스케일의 Medium(W500)과
 * Bold(W700) 자리도 SemiBold 파일로 그린다(Phase 0 B안, 브리핑 P7). 글꼴 참조는 이 파일 한곳에만 둔다.
 */
@Composable
fun pretendardFontFamily(): FontFamily {
    val regular = Font(Res.font.pretendard_regular, FontWeight.W400)
    val semiBoldW500 = Font(Res.font.pretendard_semibold, FontWeight.W500)
    val semiBold = Font(Res.font.pretendard_semibold, FontWeight.W600)
    val semiBoldW700 = Font(Res.font.pretendard_semibold, FontWeight.W700)
    return remember(regular, semiBoldW500, semiBold, semiBoldW700) {
        FontFamily(regular, semiBoldW500, semiBold, semiBoldW700)
    }
}

/**
 * 앱이 쓰는 글꼴 파일 둘(Regular W400·SemiBold W600, 순서대로) — 웹이 첫 화면 전에 미리 받는다(4a H2, `preloadFont`).
 * `Res`는 `internal`이라 값만 내보낸다.
 */
val AppFontFiles: List<Pair<FontResource, FontWeight>> = listOf(
    Res.font.pretendard_regular to FontWeight.W400,
    Res.font.pretendard_semibold to FontWeight.W600
)

/**
 * 앱 글꼴 한곳(06 3절). 크기는 DESIGN.md Typography의 단계.
 * 최소 12sp(`labelSmall`). 고정 높이 텍스트 상자는 쓰지 않는다.
 */
@Composable
fun appTypography(): Typography {
    val family = pretendardFontFamily()
    return remember(family) {
        val base = Typography()
        fun TextStyle.withFamily() = copy(fontFamily = family)
        fun TextStyle.sized(size: Int, line: Int, weight: FontWeight = FontWeight.W600) = copy(
            fontFamily = family,
            fontSize = size.sp,
            lineHeight = line.sp,
            letterSpacing = 0.sp, // M3 기본 자간은 한글 낱말을 벌려 놓는다
            fontWeight = weight
        )
        Typography(
            displayLarge = base.displayLarge.withFamily(),
            displayMedium = base.displayMedium.withFamily(),
            displaySmall = base.displaySmall.withFamily(),
            headlineLarge = base.headlineLarge.sized(30, 38),
            headlineMedium = base.headlineMedium.sized(25, 32),
            headlineSmall = base.headlineSmall.sized(23, 30),
            titleLarge = base.titleLarge.sized(20, 28),
            titleMedium = base.titleMedium.sized(16, 24),
            titleSmall = base.titleSmall.sized(14, 20),
            bodyLarge = base.bodyLarge.sized(16, 24, FontWeight.W400),
            bodyMedium = base.bodyMedium.sized(14, 21, FontWeight.W400),
            bodySmall = base.bodySmall.sized(13, 19, FontWeight.W400),
            labelLarge = base.labelLarge.sized(16, 22),
            labelMedium = base.labelMedium.sized(13, 18),
            labelSmall = base.labelSmall.sized(12, 16)
        )
    }
}
