package com.cherryzp.animalshelter.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cherryzp.animalshelter.ui.theme.BadgeColors
import com.cherryzp.animalshelter.ui.theme.TABULAR_NUMBERS
import com.cherryzp.animalshelter.ui.theme.extendedColors

/** 배지 바탕·글자 색(DESIGN.md Badges). 사진 위라 라이트·다크가 같다. */
@Composable
@ReadOnlyComposable
fun StatusKind.badgeColors(): BadgeColors {
    val colors = MaterialTheme.extendedColors
    return when (this) {
        StatusKind.NOTICING -> colors.noticing
        StatusKind.CLOSING_SOON -> colors.closingSoon
        StatusKind.PROTECTING -> colors.protecting
        StatusKind.ENDED, StatusKind.UNKNOWN -> colors.ended
    }
}

/**
 * 상태 배지: 불투명 배경, 알약, 글자 필수(색만으로 구분하지 않는다), 애니메이션 없음.
 * 사진 위에 얹는다(06 2.3 — 사진 위에는 배지만). 스크린 리더에는 "D-4" 대신 상태 문장(`a11y_days_left` 등, C2②).
 * 문장은 설명이 아니라 글 의미로 준다(5a-live M5): CMP 1.12.2 웹은 설명을 역할 없는 `div`의 `aria-label`로 내는데
 * 브라우저가 그것을 이름으로 쓰지 않아 배지가 접근성 트리에서 빠졌다. 글 의미는 `innerText`로 나간다.
 * Android 낭독은 그대로다. 카드 안의 배지는 카드가 의미를 한 문장으로 덮는다.
 * @param onPage 사진이 아니라 화면 바탕 위에 둔다(상세의 이름 옆)
 */
@Composable
fun StatusBadge(
    status: StatusUi,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.labelSmall,
    border: BorderStroke? = null,
    onPage: Boolean = false,
) {
    // 공고중 배지는 화면 바탕과 같은 밝은 색이라 사진 밖에서는 묻힌다 → 베이지
    val colors = if (onPage && status.kind == StatusKind.NOTICING) {
        BadgeColors(
            MaterialTheme.colorScheme.surfaceContainer,
            MaterialTheme.colorScheme.onSurface
        )
    } else {
        status.kind.badgeColors()
    }
    val a11y = status.a11y.resolve()
    Surface(
        modifier = modifier.clearAndSetSemantics { text = AnnotatedString(a11y) },
        shape = CircleShape,
        color = colors.container,
        contentColor = colors.content,
        border = border
    ) {
        Text(
            text = status.label.resolve(),
            style = textStyle.copy(fontFeatureSettings = TABULAR_NUMBERS),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
