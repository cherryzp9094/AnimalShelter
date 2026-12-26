package com.cherryzp.animalshelter.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.SearchFilter
import com.cherryzp.animalshelter.model.SortOrder
import com.cherryzp.animalshelter.platform.ExternalActions
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.a11y_loading
import com.cherryzp.animalshelter.resources.action_official_site
import com.cherryzp.animalshelter.resources.action_retry
import com.cherryzp.animalshelter.resources.action_view_bookmarks
import com.cherryzp.animalshelter.resources.empty_change_filter
import com.cherryzp.animalshelter.resources.empty_results
import com.cherryzp.animalshelter.resources.empty_results_month
import com.cherryzp.animalshelter.resources.empty_results_region
import com.cherryzp.animalshelter.resources.empty_widen_all
import com.cherryzp.animalshelter.resources.empty_widen_region
import com.cherryzp.animalshelter.resources.error_network
import com.cherryzp.animalshelter.resources.list_end
import com.cherryzp.animalshelter.resources.list_end_month
import com.cherryzp.animalshelter.resources.list_total_count
import com.cherryzp.animalshelter.ui.common.AnimalCardUi
import com.cherryzp.animalshelter.ui.common.AnimalGrid
import com.cherryzp.animalshelter.ui.common.FullScreenMessage
import com.cherryzp.animalshelter.ui.common.MessageAction
import com.cherryzp.animalshelter.ui.common.MessageSnackbarEffect
import com.cherryzp.animalshelter.ui.common.OFFICIAL_SITE_URL
import com.cherryzp.animalshelter.ui.common.SlowText
import com.cherryzp.animalshelter.ui.common.listTopBarScrollBehavior
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.common.pluralText
import com.cherryzp.animalshelter.ui.common.progressName
import com.cherryzp.animalshelter.ui.common.rememberIsSlow
import com.cherryzp.animalshelter.ui.common.rememberPaneLazyGridState
import com.cherryzp.animalshelter.ui.common.rememberScrollToTop
import com.cherryzp.animalshelter.ui.common.resetToTop
import com.cherryzp.animalshelter.ui.common.resolve
import com.cherryzp.animalshelter.ui.common.statusMessage
import com.cherryzp.animalshelter.ui.common.uiText
import com.cherryzp.animalshelter.ui.preview.PreviewData
import com.cherryzp.animalshelter.ui.theme.AnimalShelterTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.stringResource

/** 마지막에서 이 번째 항목이 보이면 다음 페이지(브리핑 A12). */
private const val NEAR_END_OFFSET = 6

/** 목록 화면(ViewModel을 받아 상태를 모은다). 탐색은 콜백으로 — nav entry가 한다(P2). */
@Composable
fun AnimalListScreen(
    viewModel: AnimalListViewModel,
    onOpenFilter: () -> Unit,
    onOpenAnimal: (AnimalCardUi) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    selectedDesertionNo: String? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AnimalListScreen(
        state = state,
        onOpenFilter = onOpenFilter,
        onOpenAnimal = onOpenAnimal,
        onOpenBookmarks = onOpenBookmarks,
        onOpenSettings = onOpenSettings,
        onRefresh = viewModel::onRefresh,
        onRetry = viewModel::onRetry,
        onNearEnd = viewModel::onNearEnd,
        onWidenRegion = viewModel::onWidenRegion,
        onSortSelected = viewModel::onSortSelected,
        onQuickKind = viewModel::onQuickKind,
        onToggleNoticing = viewModel::onToggleNoticing,
        onToggleLayout = viewModel::onToggleLayout,
        onToggleBookmark = viewModel::onToggleBookmark,
        onMessageShown = viewModel::onMessageShown,
        onMessageAction = { action, id ->
            val link = state.message?.link
            viewModel.onMessageAction(action, id)
            if (action == MessageAction.COPY_LINK && link != null) {
                ExternalActions.copyText(link, viewModel::onLinkCopied)
            }
        },
        onOpenOfficialSite = {
            viewModel.onExternalActionResult(ExternalActions.openUrl(OFFICIAL_SITE_URL))
        },
        modifier = modifier,
        selectedDesertionNo = selectedDesertionNo
    )
}

/** 목록 화면(상태만 — `@Preview`·UI 테스트). 03 2.1, 브리핑 A6~A15. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalListScreen(
    state: AnimalListUiState,
    onOpenFilter: () -> Unit,
    onOpenAnimal: (AnimalCardUi) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefresh: (byPull: Boolean) -> Unit,
    onRetry: () -> Unit,
    onNearEnd: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    onQuickKind: (AnimalKind?) -> Unit,
    onToggleNoticing: () -> Unit,
    onToggleLayout: () -> Unit,
    onToggleBookmark: (desertionNo: String) -> Unit,
    onMessageShown: (id: Long) -> Unit,
    onMessageAction: (action: MessageAction, id: Long) -> Unit,
    modifier: Modifier = Modifier,
    onOpenOfficialSite: () -> Unit = {},
    onWidenRegion: () -> Unit = {},
    selectedDesertionNo: String? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // 목록 칸 entry 안 — 두 칸 ↔ 한 칸 장면을 오가도 굳지 않게(4a-fixes 검토 G1)
    val gridState = rememberPaneLazyGridState()
    // 그리드 갈래(첫 로딩·빈 결과·오류 전체 화면이 아닐 때)인지 — 아니면 바를 맨 위 상태로(4a 검토 F2)
    val gridShown = !state.isInitialLoading && state.fullScreen == null
    val scrollBehavior = listTopBarScrollBehavior(gridState, gridShown)

    MessageSnackbarEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = onMessageShown,
        onAction = { action, id ->
            onMessageAction(action, id)
            if (action == MessageAction.VIEW_BOOKMARKS) onOpenBookmarks()
        }
    )

    // 조건·정렬이 바뀌면 맨 위로(처음 그릴 때·다른 화면에서 돌아올 때는 위치를 지킨다)
    var shownQueryKey by rememberSaveable { mutableStateOf(state.queryKey) }
    var expandTopBar by remember { mutableStateOf(false) }
    if (state.queryKey != shownQueryKey) {
        shownQueryKey = state.queryKey
        gridState.requestScrollToItem(0)
        expandTopBar = true
    }
    // 프로그램 스크롤은 바에 전달되지 않는다 — 맨 위로 올릴 때 바도 맨 위 상태로(N4: 접힌 바를 펼친다, 4a 검토 F2:
    // pinned의 스크롤 색도 끈다). 컴포지션 중이 아니라 효과에서 쓴다
    LaunchedEffect(expandTopBar) {
        if (expandTopBar) {
            scrollBehavior.state.resetToTop()
            expandTopBar = false
        }
    }

    val scrollToTop = rememberScrollToTop(gridState, scrollBehavior.state)

    val currentOnNearEnd by rememberUpdatedState(onNearEnd)
    LaunchedEffect(gridState) {
        snapshotFlow {
            val info = gridState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: -1) to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (last, total) -> total > 0 && last >= total - 1 - NEAR_END_OFFSET }
            .collect { currentOnNearEnd() }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ListTopBar(
                onTitleTap = scrollToTop,
                layout = state.layout,
                onOpenFilter = onOpenFilter,
                onToggleLayout = onToggleLayout,
                onOpenBookmarks = onOpenBookmarks,
                onRefresh = { onRefresh(false) },
                onOpenSettings = onOpenSettings,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val direction = LocalLayoutDirection.current
        val outer = PaddingValues(
            start = innerPadding.calculateStartPadding(direction),
            end = innerPadding.calculateEndPadding(direction),
            bottom = innerPadding.calculateBottomPadding()
        )
        Box(Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding())) {
            // 첫 로딩·빈 결과·오류도 목록 머리 아래에 보인다 — 조건을 바로 고칠 수 있고, 칩의 초점도 남는다
            TouchPullToRefresh(
                isRefreshing = state.refreshIndicator == RefreshIndicator.PULL,
                onRefresh = { onRefresh(true) },
                modifier = Modifier.fillMaxSize()
            ) {
                AnimalGrid(
                    items = state.items,
                    layout = state.layout,
                    onCardClick = onOpenAnimal,
                    onBookmarkClick = { onToggleBookmark(it.desertionNo) },
                    state = gridState,
                    contentPadding = outer,
                    selectedDesertionNo = selectedDesertionNo,
                    header = {
                        wideItem("list_header") {
                            ListHeader(
                                state = state,
                                onQuickKind = onQuickKind,
                                onToggleNoticing = onToggleNoticing,
                                onOpenFilter = onOpenFilter,
                                onSortSelected = onSortSelected
                            )
                        }
                        listBody(
                            state = state,
                            onOpenFilter = onOpenFilter,
                            onWidenRegion = onWidenRegion,
                            onRetry = onRetry,
                            onOpenOfficialSite = onOpenOfficialSite,
                            onOpenBookmarks = onOpenBookmarks
                        )
                    },
                    footer = {
                        listFooter(
                            footer = state.footer,
                            isDefaultDateWindow = state.isDefaultDateWindow,
                            onRetry = onRetry,
                            onOpenOfficialSite = onOpenOfficialSite
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (state.refreshIndicator == RefreshIndicator.BAR) {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth().align(Alignment.TopCenter)
                        .progressName(stringResource(Res.string.a11y_loading))
                )
            }
        }
    }
}

/** 전체 폭을 쓰는 그리드 항목. */
private fun LazyGridScope.wideItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }
}

/** 카드가 없을 때 목록 머리 아래: 첫 로딩 / 빈 결과 / 오류. */
private fun LazyGridScope.listBody(
    state: AnimalListUiState,
    onOpenFilter: () -> Unit,
    onWidenRegion: () -> Unit,
    onRetry: () -> Unit,
    onOpenOfficialSite: () -> Unit,
    onOpenBookmarks: () -> Unit,
) {
    val fullScreen = state.fullScreen
    when {
        state.isInitialLoading -> wideItem("loading") {
            FirstLoading(onOpenBookmarks)
        }

        fullScreen is FullScreenState.EmptyRegion -> wideItem("empty_region") {
            FullScreenMessage(
                text = stringResource(Res.string.empty_results_region, fullScreen.name),
                primaryLabel = fullScreen.widerName
                    ?.let { stringResource(Res.string.empty_widen_region, it) }
                    ?: stringResource(Res.string.empty_widen_all),
                onPrimary = onWidenRegion,
                secondaryLabel = stringResource(Res.string.empty_change_filter),
                onSecondary = onOpenFilter,
                scroll = false,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        }

        fullScreen is FullScreenState.Empty -> wideItem("empty") {
            FullScreenMessage(
                text = stringResource(
                    if (state.isDefaultDateWindow) {
                        Res.string.empty_results_month
                    } else {
                        Res.string.empty_results
                    }
                ),
                primaryLabel = stringResource(Res.string.empty_change_filter),
                onPrimary = onOpenFilter,
                scroll = false,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        }

        fullScreen is FullScreenState.Error -> wideItem("error") {
            FullScreenMessage(
                text = fullScreen.text.resolve(),
                // 다시 불러도 소용없는 오류면 같은 공고를 볼 수 있는 곳으로
                primaryLabel = stringResource(
                    if (fullScreen.canRetry) {
                        Res.string.action_retry
                    } else {
                        Res.string.action_official_site
                    }
                ),
                onPrimary = if (fullScreen.canRetry) onRetry else onOpenOfficialSite,
                secondaryLabel = stringResource(Res.string.action_view_bookmarks),
                onSecondary = onOpenBookmarks,
                scroll = false,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        }
    }
}

/** 첫 로딩. 느리면 진행 표시 아래에 한 문장과, 기다리는 동안 볼 수 있는 북마크. */
@Composable
private fun FirstLoading(onOpenBookmarks: () -> Unit) {
    val slow = rememberIsSlow()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 96.dp, bottom = 48.dp)
    ) {
        CircularProgressIndicator(
            Modifier.progressName(stringResource(Res.string.a11y_loading))
        )
        if (slow) {
            SlowText(Modifier.padding(top = 24.dp))
            TextButton(
                onClick = onOpenBookmarks,
                modifier = Modifier.outerFocusRing().heightIn(min = 48.dp)
            ) { Text(stringResource(Res.string.action_view_bookmarks)) }
        }
    }
}

/** 그리드 끝 행(A11, F7): 받는 중 / 마지막 / 다음 페이지 실패(+ 다시 시도, 소용없으면 공식 사이트). */
private fun LazyGridScope.listFooter(
    footer: ListFooter,
    isDefaultDateWindow: Boolean,
    onRetry: () -> Unit,
    onOpenOfficialSite: () -> Unit,
) {
    if (footer == ListFooter.None) return
    item(key = "footer", span = { GridItemSpan(maxLineSpan) }, contentType = "footer") {
        Box(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (footer) {
                ListFooter.Loading -> CircularProgressIndicator(
                    Modifier.size(24.dp).progressName(stringResource(Res.string.a11y_loading)),
                    strokeWidth = 2.dp
                )

                ListFooter.End -> Text(
                    text = stringResource(
                        if (isDefaultDateWindow) {
                            Res.string.list_end_month
                        } else {
                            Res.string.list_end
                        }
                    ),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                is ListFooter.Failed -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = footer.text.resolve(),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.statusMessage()
                    )
                    TextButton(
                        onClick = if (footer.canRetry) onRetry else onOpenOfficialSite,
                        modifier = Modifier.outerFocusRing().heightIn(min = 48.dp)
                    ) {
                        Text(
                            stringResource(
                                if (footer.canRetry) {
                                    Res.string.action_retry
                                } else {
                                    Res.string.action_official_site
                                }
                            )
                        )
                    }
                }

                ListFooter.None -> Unit
            }
        }
    }
}

@Composable
private fun PreviewList(state: AnimalListUiState) {
    AnimalShelterTheme {
        AnimalListScreen(
            state = state,
            onOpenFilter = {},
            onOpenAnimal = {},
            onOpenBookmarks = {},
            onOpenSettings = {},
            onRefresh = {},
            onRetry = {},
            onNearEnd = {},
            onSortSelected = {},
            onQuickKind = {},
            onToggleNoticing = {},
            onToggleLayout = {},
            onToggleBookmark = {},
            onMessageShown = {},
            onMessageAction = { _, _ -> }
        )
    }
}

@Preview
@Composable
private fun AnimalListDataPreview() {
    PreviewList(
        AnimalListUiState(
            condition = conditionParts(
                SearchFilter(),
                SortOrder.LATEST,
                PreviewData.today
            ),
            header = pluralText(Res.plurals.list_total_count, 7544, "7,544"),
            items = PreviewData.cards,
            footer = ListFooter.End
        )
    )
}

@Preview
@Composable
private fun AnimalListEmptyPreview() {
    PreviewList(AnimalListUiState(fullScreen = FullScreenState.Empty))
}

@Preview
@Composable
private fun AnimalListErrorPreview() {
    PreviewList(
        AnimalListUiState(
            fullScreen = FullScreenState.Error(uiText(Res.string.error_network), canRetry = true)
        )
    )
}
