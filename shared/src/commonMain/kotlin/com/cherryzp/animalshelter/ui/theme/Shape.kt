package com.cherryzp.animalshelter.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 앱 모양(DESIGN.md Shapes): `large` = 2열·상세 사진, `extraLarge` = 1열 사진, `medium` = 상자.
 * 버튼·칩·배지는 알약(`CircleShape`), 메뉴·대화상자는 [DialogShape].
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(36.dp),
    extraLarge = RoundedCornerShape(44.dp)
)

/** 메뉴·대화상자 — M3 기본은 `extraLarge`라 44dp가 되지 않게 따로 준다. */
val DialogShape = RoundedCornerShape(28.dp)
