package com.cherryzp.animalshelter.ui.common

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

/** 플랫폼이 보내는 "맨 위로"(`PlatformHooks.scrollToTopRequests` — 아이폰 상태 표시줄 누름). */
val LocalScrollToTopRequests = staticCompositionLocalOf<Flow<Unit>> { emptyFlow() }

/**
 * 그리드를 맨 위로 보내는 동작(제목 누름). 플랫폼 요청([LocalScrollToTopRequests])도 여기서 받는다. 움직임 줄이기면
 * 바로 옮긴다. 올라가는 중에 끌면 거기서 멈추고 바도 그대로 둔다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberScrollToTop(gridState: LazyGridState, barState: TopAppBarState): () -> Unit {
    val reducedMotion by rememberUpdatedState(LocalReducedMotion.current)
    val scope = rememberCoroutineScope()
    val scroll: suspend () -> Unit = remember(gridState, barState) {
        {
            if (reducedMotion) gridState.scrollToItem(0) else gridState.animateScrollToItem(0)
            barState.resetToTop()
        }
    }
    ScrollToTopEffect(scroll)
    return remember(scope, scroll) { { scope.launch { scroll() } } }
}

/** 플랫폼의 "맨 위로" 요청을 받는 `rememberScrollState()` — 목록이 아닌 화면(상세·보호소·설정·안내)용. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberTopScrollState(barState: TopAppBarState): ScrollState {
    val state = rememberScrollState()
    val reducedMotion by rememberUpdatedState(LocalReducedMotion.current)
    ScrollToTopEffect(
        remember(state, barState) {
            {
                if (reducedMotion) state.scrollTo(0) else state.animateScrollTo(0)
                barState.resetToTop()
            }
        }
    )
    return state
}

@Composable
private fun ScrollToTopEffect(scroll: suspend () -> Unit) {
    val requests = LocalScrollToTopRequests.current
    LaunchedEffect(requests, scroll) {
        // 끌기가 끼어들면 그 스크롤만 취소되고 수집은 이어진다 — 자식 코루틴으로 띄운다
        requests.collect { launch { scroll() } }
    }
}

/**
 * 제목을 누르면 [onTap](맨 위로). 모양·물결·초점은 없다 — 화면 낭독기에는 제목(heading)으로만 남고, 키보드 이동에
 * 멈추는 곳이 늘지 않는다. 누르는 높이는 48dp.
 */
internal fun Modifier.titleTap(onTap: () -> Unit): Modifier =
    pointerInput(onTap) { detectTapGestures(onTap = { onTap() }) }
        .minimumInteractiveComponentSize()
