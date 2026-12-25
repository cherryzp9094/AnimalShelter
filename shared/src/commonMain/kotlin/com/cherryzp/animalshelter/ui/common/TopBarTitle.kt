package com.cherryzp.animalshelter.ui.common

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

private val MinTitleSize = 14.sp

/** 화면 제목 한 줄. 200% 확대한 폰처럼 좁으면 자르지 않고 글자를 줄인다. */
@Composable
internal fun TopBarTitle(text: String, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.headlineMedium
    Text(
        text = text,
        style = style,
        autoSize = TextAutoSize.StepBased(
            minFontSize = MinTitleSize,
            maxFontSize = style.fontSize,
            stepSize = 1.sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}
