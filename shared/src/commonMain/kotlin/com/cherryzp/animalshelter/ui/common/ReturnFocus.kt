package com.cherryzp.animalshelter.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.delay

/** 돌아온 뒤 이 시간 안에 그 항목이 보이지 않으면 초점을 돌려놓지 않는다(나중에 스크롤로 나타날 때 초점을 뺏지 않게). */
private const val RETURN_FOCUS_WINDOW_MILLIS = 1_000L

/**
 * 다른 화면을 열었던 항목으로 키보드 초점을 돌려놓는다(접근성 A11Y-06). 항목을 열 때 [onOpened]로 키를 적어 두고,
 * 화면이 다시 만들어지면(뒤로) 그 키의 [Modifier.returnFocus]가 한 번 초점을 받는다. 터치에서는 누르는 곳이 초점을 받지
 * 않아 아무 일도 없다.
 */
class ReturnFocus(private val opened: MutableState<String?>) {
    internal var pending: String? by mutableStateOf(opened.value)

    fun onOpened(key: String) {
        opened.value = key
    }
}

@Composable
fun rememberReturnFocus(): ReturnFocus {
    val opened = rememberSaveable { mutableStateOf<String?>(null) }
    val returnFocus = remember { ReturnFocus(opened) }
    LaunchedEffect(returnFocus) {
        delay(RETURN_FOCUS_WINDOW_MILLIS)
        returnFocus.pending = null
    }
    return returnFocus
}

/** [key]로 연 뒤 돌아왔으면 초점을 받는다. 누르는 modifier보다 앞에 둔다. */
@Composable
fun Modifier.returnFocus(returnFocus: ReturnFocus, key: String): Modifier {
    val requester = remember { FocusRequester() }
    if (returnFocus.pending == key) {
        LaunchedEffect(requester) {
            withFrameNanos { } // 배치된 뒤에
            requester.requestFocus()
            returnFocus.pending = null
        }
    }
    return focusRequester(requester)
}
