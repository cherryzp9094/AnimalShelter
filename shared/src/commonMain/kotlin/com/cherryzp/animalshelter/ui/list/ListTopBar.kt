package com.cherryzp.animalshelter.ui.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cherryzp.animalshelter.model.ListLayout
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.action_bookmarks
import com.cherryzp.animalshelter.resources.action_filter
import com.cherryzp.animalshelter.resources.action_layout_grid
import com.cherryzp.animalshelter.resources.action_layout_large
import com.cherryzp.animalshelter.resources.action_more
import com.cherryzp.animalshelter.resources.action_refresh
import com.cherryzp.animalshelter.resources.action_settings
import com.cherryzp.animalshelter.resources.ic_bookmark_border
import com.cherryzp.animalshelter.resources.ic_grid_view
import com.cherryzp.animalshelter.resources.ic_tune
import com.cherryzp.animalshelter.resources.ic_view_agenda
import com.cherryzp.animalshelter.resources.title_list
import com.cherryzp.animalshelter.ui.common.LARGE_FONT_SCALE
import com.cherryzp.animalshelter.ui.common.RowFocusCorner
import com.cherryzp.animalshelter.ui.common.TestTags
import com.cherryzp.animalshelter.ui.common.innerFocusRing
import com.cherryzp.animalshelter.ui.common.titleTap
import com.cherryzp.animalshelter.ui.theme.DialogShape
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 바가 받은 폭이 이 이상이면 보기 전환을 바의 아이콘으로(브리핑 A6 — 360dp 폰에서 제목이 잘리지 않게). */
private val InlineLayoutToggleWidth = 480.dp

/**
 * 목록 상단 바(브리핑 A6): 조건 · [넓으면 보기 전환] · 북마크 · 더 보기(보기 전환 · 새로고침 · 설정).
 * 글자를 크게 하고 폭이 좁으면 제목이 잘리지 않게 북마크를 더 보기로 옮긴다. 정렬은 목록 머리에 있다.
 * 제목을 누르면 맨 위로([onTitleTap]).
 * 새로고침은 모든 플랫폼의 더 보기에 둔다(웹 마우스·TalkBack 사용자의 당겨서 새로고침 대체).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListTopBar(
    layout: ListLayout,
    onOpenFilter: () -> Unit,
    onToggleLayout: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onTitleTap: () -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    // 지금과 반대 모드의 아이콘·문구(03 2.1)
    val toggle = if (layout == ListLayout.GRID) {
        LayoutToggle(Res.drawable.ic_view_agenda, Res.string.action_layout_large)
    } else {
        LayoutToggle(Res.drawable.ic_grid_view, Res.string.action_layout_grid)
    }
    BoxWithConstraints(modifier = modifier) {
        val inlineToggle = maxWidth >= InlineLayoutToggleWidth
        val largeFont = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
        val narrow = maxWidth < NarrowBarWidth
        val inlineBookmarks = inlineToggle || (!largeFont && !narrow)
        TopAppBar(
            title = {
                Text(
                    stringResource(Res.string.title_list),
                    style = if (inlineBookmarks) {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    maxLines = if (narrow) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.titleTap(onTitleTap).semantics { heading() }
                )
            },
            scrollBehavior = scrollBehavior,
            modifier = Modifier.testTag(TestTags.LIST_TOP_BAR),
            actions = {
                IconButton(
                    onClick = onOpenFilter,
                    modifier = Modifier.innerFocusRing().testTag(TestTags.OPEN_FILTER)
                ) {
                    Icon(
                        painterResource(Res.drawable.ic_tune),
                        contentDescription = stringResource(Res.string.action_filter)
                    )
                }
                if (inlineToggle) {
                    IconButton(onClick = onToggleLayout, modifier = Modifier.innerFocusRing()) {
                        Icon(
                            painterResource(toggle.icon),
                            contentDescription = stringResource(toggle.label)
                        )
                    }
                }
                if (inlineBookmarks) {
                    IconButton(
                        onClick = onOpenBookmarks,
                        modifier = Modifier.innerFocusRing().testTag(TestTags.OPEN_BOOKMARKS)
                    ) {
                        Icon(
                            painterResource(Res.drawable.ic_bookmark_border),
                            contentDescription = stringResource(Res.string.action_bookmarks)
                        )
                    }
                }
                MoreAction(
                    toggle = toggle.takeUnless { inlineToggle },
                    onOpenBookmarks = onOpenBookmarks.takeUnless { inlineBookmarks },
                    onToggleLayout = onToggleLayout,
                    onRefresh = onRefresh,
                    onOpenSettings = onOpenSettings
                )
            }
        )
    }
}

private data class LayoutToggle(val icon: DrawableResource, val label: StringResource)

@Composable
private fun MoreAction(
    toggle: LayoutToggle?,
    onOpenBookmarks: (() -> Unit)?,
    onToggleLayout: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.innerFocusRing()) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(Res.string.action_more))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = DialogShape
        ) {
            onOpenBookmarks?.let { open ->
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.action_bookmarks)) },
                    leadingIcon = {
                        Icon(
                            painterResource(Res.drawable.ic_bookmark_border),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        expanded = false
                        open()
                    },
                    modifier = Modifier
                        .innerFocusRing(RowFocusCorner)
                        .testTag(TestTags.OPEN_BOOKMARKS)
                )
            }
            toggle?.let {
                DropdownMenuItem(
                    text = { Text(stringResource(it.label)) },
                    leadingIcon = { Icon(painterResource(it.icon), contentDescription = null) },
                    onClick = {
                        expanded = false
                        onToggleLayout()
                    },
                    modifier = Modifier.innerFocusRing(RowFocusCorner)
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.action_refresh)) },
                leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                onClick = {
                    expanded = false
                    onRefresh()
                },
                modifier = Modifier.innerFocusRing(RowFocusCorner)
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.action_settings)) },
                leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                onClick = {
                    expanded = false
                    onOpenSettings()
                },
                modifier = Modifier.innerFocusRing(RowFocusCorner)
            )
        }
    }
}

/** 이보다 좁으면(200% 확대한 폰) 큰 제목과 버튼 셋이 함께 들어가지 않는다. */
private val NarrowBarWidth = 280.dp
