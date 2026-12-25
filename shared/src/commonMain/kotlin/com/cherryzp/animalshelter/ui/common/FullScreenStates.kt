package com.cherryzp.animalshelter.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.a11y_loading
import com.cherryzp.animalshelter.resources.loading_slow
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

// 빈 상태·오류·첫 로딩(03 0.2, 06 4.4): 그림 없이 상자에 한 문장 + 할 일.

/**
 * 로딩 뒤 나타나는 안내 문장(5a Y1, WCAG 4.1.3 상태 메시지): polite 라이브 영역 — 화면 읽기가 나타나거나 바뀔 때
 * 저절로 읽는다(Android TalkBack — M3 스낵바와 같은 방식). 문장 `Text`에만 단다(버튼·아이콘·묶음에는 달지 않는다,
 * `Assertive`는 쓰지 않는다).
 */
fun Modifier.statusMessage(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }

/**
 * 진행 표시의 이름(5a Y2): [name]은 `stringResource(Res.string.a11y_loading)`. 라이브 영역은 달지 않는다 — 열 때 바로
 * 보이고, 끝나면 [statusMessage] 문장이 알린다.
 */
fun Modifier.progressName(name: String): Modifier = semantics { contentDescription = name }

/** 이만큼 지나도 받는 중이면 느리다고 알린다. */
private const val SLOW_MILLIS = 4_000L

/** 처음 그린 뒤 [SLOW_MILLIS]가 지났는가. */
@Composable
fun rememberIsSlow(): Boolean {
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SLOW_MILLIS)
        slow = true
    }
    return slow
}

/** 화면 가운데 진행 표시(이름 `a11y_loading`). 느리면 아래에 한 문장 — 진행 표시는 움직이지 않는다. */
@Composable
fun CenteredLoading(modifier: Modifier = Modifier) {
    val loading = stringResource(Res.string.a11y_loading)
    val slow = rememberIsSlow()
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.progressName(loading))
        if (slow) SlowText(Modifier.padding(start = 24.dp, end = 24.dp, top = 160.dp))
    }
}

/** 느린 연결 한 문장. */
@Composable
fun SlowText(modifier: Modifier = Modifier) {
    WordText(
        text = stringResource(Res.string.loading_slow),
        style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.statusMessage()
    )
}

/**
 * 결과가 비었을 때의 한 화면: 베이지 상자에 한 문장([text])과 덧붙임([hint]), 그 아래 할 일. [primaryLabel]은 갈색 버튼,
 * [secondaryLabel]은 글자 버튼(없으면 숨김) — 노란 버튼은 전화에만 쓴다.
 * 큰 글자에서도 잘리지 않게 세로로 스크롤된다. 이미 스크롤되는 목록 안에 넣을 때는 [scroll]을 끈다(화면을 채우지도 않는다).
 */
@Composable
fun FullScreenMessage(
    text: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    primaryLabel: String? = null,
    onPrimary: () -> Unit = {},
    secondaryLabel: String? = null,
    onSecondary: () -> Unit = {},
    scroll: Boolean = true,
) {
    Box(
        modifier = if (scroll) {
            modifier.fillMaxSize().verticalScroll(rememberScrollState())
        } else {
            modifier.fillMaxWidth()
        },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(if (scroll) 24.dp else 0.dp).widthIn(max = 480.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    WordText(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge
                            .copy(textAlign = TextAlign.Center),
                        modifier = Modifier.statusMessage()
                    )
                    hint?.let {
                        WordText(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium
                                .copy(textAlign = TextAlign.Center),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            primaryLabel?.let {
                Button(
                    onClick = onPrimary,
                    modifier = Modifier.outerFocusRing().heightIn(min = BottomBarButtonHeight)
                ) { Text(it) }
            }
            secondaryLabel?.let {
                TextButton(
                    onClick = onSecondary,
                    modifier = Modifier.outerFocusRing().heightIn(min = 48.dp)
                ) { Text(it) }
            }
        }
    }
}
