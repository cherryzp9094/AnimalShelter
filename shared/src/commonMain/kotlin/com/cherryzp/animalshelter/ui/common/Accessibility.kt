package com.cherryzp.animalshelter.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val FocusRingWidth = 3.dp

/** 바깥 링: 누르는 곳에서 2dp 띄운다(카드·버튼·칩). */
private val OutsideGap = 2.dp

/** 안쪽 링: 48dp 누름 칸 안에 그린다(아이콘 버튼·줄·메뉴 항목·세그먼트 — 옆과 붙어 있거나 잘리는 곳). */
private val InsideGap = -FocusRingWidth

/** 완전히 둥근 모서리(버튼·아이콘 버튼). */
private val FullCorner = 100.dp

/**
 * 키보드 초점 링(4a M1을 모든 누르는 곳으로 넓힘): 키보드 입력 모드에서 초점이 오면 3dp `secondary` 테두리를 그린다.
 * M3 기본 초점 표시(10% 색 층)는 바탕과 거의 구별되지 않는다. **누르는 modifier보다 앞에** 둔다.
 */
@Composable
private fun Modifier.focusRing(
    corner: Dp,
    gap: Dp,
    color: Color,
    bottomCorner: Dp = corner,
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val visible = focused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    return onFocusChanged { focused = it.isFocused }.drawWithContent {
        drawContent()
        if (!visible) return@drawWithContent
        val stroke = FocusRingWidth.toPx()
        val inset = gap.toPx() + stroke / 2f // 선의 가운데까지
        val ring = Size(size.width + inset * 2f, size.height + inset * 2f)
        fun radius(of: Dp) = CornerRadius((of.toPx() + inset).coerceIn(0f, ring.minDimension / 2f))
        val outline = RoundRect(
            rect = Rect(Offset(-inset, -inset), ring),
            topLeft = radius(corner),
            topRight = radius(corner),
            bottomRight = radius(bottomCorner),
            bottomLeft = radius(bottomCorner)
        )
        drawPath(
            path = Path().apply { addRoundRect(outline) },
            color = color,
            style = Stroke(width = stroke)
        )
    }
}

/** 카드·칩·버튼 둘레의 초점 링. [corner]를 안 주면 양 끝이 둥근 모양(버튼). */
@Composable
fun Modifier.outerFocusRing(corner: Dp = FullCorner, bottomCorner: Dp = corner): Modifier =
    focusRing(corner, OutsideGap, MaterialTheme.colorScheme.secondary, bottomCorner)

/** 누름 칸 안쪽의 초점 링. [corner]를 안 주면 동그라미(아이콘 버튼). 사진 뷰어처럼 바탕이 검으면 [color]를 준다. */
@Composable
fun Modifier.innerFocusRing(
    corner: Dp = FullCorner,
    color: Color = MaterialTheme.colorScheme.secondary,
): Modifier = focusRing(corner, InsideGap, color)

/** 줄·메뉴 항목·세그먼트의 안쪽 초점 링 모서리. */
val RowFocusCorner = 4.dp

/**
 * 하나만 고르는 항목의 선택 여부를 켜짐·꺼짐으로도 알린다. CMP 웹은 라디오의 `aria-checked`를 `toggleableState`에서만
 * 만들어, `selected`만 있으면 고른 항목도 "선택 안 됨"으로 읽힌다(1.13.0 확인).
 */
fun Modifier.choiceState(selected: Boolean): Modifier =
    semantics { toggleableState = ToggleableState(selected) }
