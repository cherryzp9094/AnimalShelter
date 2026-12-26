package com.cherryzp.animalshelter.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cherryzp.animalshelter.data.api.ApiEndpoint
import com.cherryzp.animalshelter.data.api.ApiError
import com.cherryzp.animalshelter.data.api.EndpointSelector
import com.cherryzp.animalshelter.data.repository.AnimalRepository
import com.cherryzp.animalshelter.data.repository.BookmarkRepository
import com.cherryzp.animalshelter.data.repository.LoadState
import com.cherryzp.animalshelter.data.repository.SearchResults
import com.cherryzp.animalshelter.data.repository.SettingsRepository
import com.cherryzp.animalshelter.di.AppConfig
import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.ListLayout
import com.cherryzp.animalshelter.model.NoticeState
import com.cherryzp.animalshelter.model.SearchFilter
import com.cherryzp.animalshelter.model.SortOrder
import com.cherryzp.animalshelter.model.isEndedByDeath
import com.cherryzp.animalshelter.model.seoulTodayStream
import com.cherryzp.animalshelter.model.showsEndedByDeath
import com.cherryzp.animalshelter.platform.CopyFeedback
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.bookmark_added
import com.cherryzp.animalshelter.resources.bookmark_removed
import com.cherryzp.animalshelter.resources.external_open_failed
import com.cherryzp.animalshelter.resources.list_collecting_notices
import com.cherryzp.animalshelter.resources.list_load_more_failed
import com.cherryzp.animalshelter.resources.list_noticing_count
import com.cherryzp.animalshelter.resources.list_total_count
import com.cherryzp.animalshelter.resources.list_total_count_about
import com.cherryzp.animalshelter.ui.bookmarks.RecoveryNotice
import com.cherryzp.animalshelter.ui.common.MessageAction
import com.cherryzp.animalshelter.ui.common.MessageIds
import com.cherryzp.animalshelter.ui.common.UiMessage
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.canRetry
import com.cherryzp.animalshelter.ui.common.clearIfShown
import com.cherryzp.animalshelter.ui.common.formatCount
import com.cherryzp.animalshelter.ui.common.linkCopied
import com.cherryzp.animalshelter.ui.common.pluralText
import com.cherryzp.animalshelter.ui.common.toCardUi
import com.cherryzp.animalshelter.ui.common.toUiText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** 총수를 "약"으로 적기 시작하는 수. */
private const val ABOUT_COUNT_FROM = 1000

/**
 * 목록 화면(03 2.1, 브리핑 3a A6~A16). 결과는 [AnimalRepository]의 앱 범위 스트림이고(D8), 이 ViewModel은
 * 그것을 카드·조건 요약·헤더·끝 행·빈/오류 상태로 바꾼다. 탐색은 모른다(화면 콜백). 일회성 안내도 상태(`message`).
 *
 * - 첫 검색: 결과를 한 번도 받지 않았으면 마지막 조건(없으면 기본)으로(A16). 코드표 Repository는 받지 않는다.
 * - 마지막 조건 저장: 결과를 **받는 데 성공한** 조건이 저장값과 다르면 저장(필터·칩 어디서 바꿔도 한곳에서).
 * - 스낵바: 목록이 있는데 새 오류(`errorId`)면 한 번. 다음 페이지 실패는 끝 행이 알린다. 5,000건 초과는 늘 안내.
 */
class AnimalListViewModel(
    private val animals: AnimalRepository,
    private val bookmarks: BookmarkRepository,
    private val settings: SettingsRepository,
    private val endpoints: EndpointSelector,
    private val clock: Clock,
    private val config: AppConfig,
) : ViewModel() {
    private enum class LastAction { SEARCH, REFRESH, SORT, LOAD_MORE }

    private data class Local(
        val pullRefreshing: Boolean = false,
        val message: UiMessage? = null,
        val lastAction: LastAction = LastAction.SEARCH,
    )

    private val local = MutableStateFlow(Local())
    private val messages = MessageIds()
    private val results: StateFlow<SearchResults> = animals.getSearchResultsStream()

    /** 이미 안내한(또는 안내하지 않기로 한) 오류. 만들 때 남아 있던 오류는 다시 알리지 않는다. */
    private var handledErrorId: Long? = results.value.takeIf { it.error != null }?.errorId

    private val bookmarkedIds = bookmarks.getBookmarksStream()
        .map { list -> list.mapTo(HashSet()) { it.animal.desertionNo } }
    private val layout = settings.getSettingsStream().map { it.listLayout }.distinctUntilChanged()

    /** 디버그 엔드포인트를 바꾸면 사진 URL도 다시 만든다(P6). */
    private val endpoint = settings.getSettingsStream().map {
        endpoints.current()
    }.distinctUntilChanged()

    val uiState: StateFlow<AnimalListUiState> =
        combine(
            results,
            bookmarkedIds,
            combine(layout, endpoint, ::Pair),
            local,
            clock.seoulTodayStream()
        ) { r, ids, (layout, endpoint), local, today ->
            buildState(r, ids, layout, endpoint, local, today)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AnimalListUiState(isInitialLoading = true)
        )

    init {
        viewModelScope.launch { startFirstSearch() }
        viewModelScope.launch { saveSuccessfulFilters() }
        viewModelScope.launch { watchErrors() }
        viewModelScope.launch { watchRecovery() }
    }

    fun onRefresh(byPull: Boolean) {
        local.update { it.copy(pullRefreshing = byPull, lastAction = LastAction.REFRESH) }
        viewModelScope.launch {
            try {
                animals.refresh()
            } finally {
                local.update { it.copy(pullRefreshing = false) }
            }
        }
    }

    /** 화면 안의 다시 시도: 보던 목록이 있고 이어 받을 것이 남았으면 보던 자리를 두고 다음 페이지, 아니면 새로고침(A11). */
    fun onRetry() {
        val r = results.value
        if (r.items.isNotEmpty() && r.canContinue()) loadMore() else onRefresh(byPull = false)
    }

    /** 스낵바의 다시 시도: 방금 실패한 동작을 다시 한다. */
    private fun retryLastAction() {
        if (local.value.lastAction ==
            LastAction.LOAD_MORE
        ) {
            loadMore()
        } else {
            onRefresh(byPull = false)
        }
    }

    private fun SearchResults.canContinue(): Boolean = sort == SortOrder.LATEST && hasMore

    /**
     * 끝에 가까워졌다(마지막에서 6번째가 보인다). 최신순·다음 있음·오류 없음·로딩 없음일 때만 다음 페이지 —
     * 실패 뒤에는 자동으로 다시 부르지 않는다(R6, 끝 행의 다시 시도로만). 5,000건 초과 안내는 오류로 보지 않는다.
     */
    fun onNearEnd() {
        val r = results.value
        val blockingError = r.error != null && r.error !is ApiError.TooManyResults
        if (r.sort != SortOrder.LATEST || !r.hasMore || blockingError) return
        if (r.loading != LoadState.IDLE || r.pendingSort != null) return
        loadMore()
    }

    fun onSortSelected(order: SortOrder) {
        local.update { it.copy(lastAction = LastAction.SORT) }
        viewModelScope.launch { animals.setSort(order) }
    }

    /** 빠른 축종 칩: 나머지 조건은 두고 축종만 바꾼다. 품종은 축종에 딸려 있어 비운다. */
    fun onQuickKind(kind: AnimalKind?) {
        val filter = results.value.filter
        if (filter.kind == kind) return
        search(filter.copy(kind = kind, kindCode = null, kindName = null))
    }

    /**
     * 공고중 칩을 켜고 끈다. 마감 임박순은 공고중만 모으는 정렬이라, 그때 끄면 최신순으로도 돌아간다 — 그러지 않으면
     * 칩을 눌러도 그대로 켜져 있다.
     */
    fun onToggleNoticing() {
        val r = results.value
        val closingSoon = (r.pendingSort ?: r.sort) == SortOrder.CLOSING_SOON
        when {
            closingSoon -> {
                onSortSelected(SortOrder.LATEST)
                // 이어지는 검색이 정렬 전환을 대신한다(목표 정렬로 검색한다, R2)
                if (r.filter.state != NoticeState.ALL) {
                    search(r.filter.copy(state = NoticeState.ALL))
                }
            }

            r.filter.state == NoticeState.NOTICE -> search(r.filter.copy(state = NoticeState.ALL))

            else -> search(r.filter.copy(state = NoticeState.NOTICE))
        }
    }

    /** 0건일 때 지역만 시/도(없으면 전국)로 넓힌다. 다른 조건은 그대로. */
    fun onWidenRegion() = search(
        results.value.filter.copy(
            sigunguCode = null,
            sigunguName = null,
            shelterRegNo = null,
            shelterName = null
        )
    )

    private fun search(filter: SearchFilter) {
        local.update { it.copy(lastAction = LastAction.SEARCH) }
        viewModelScope.launch { animals.search(filter) }
    }

    fun onToggleLayout() {
        viewModelScope.launch {
            val current = settings.getSettingsStream().first().listLayout
            settings.setListLayout(
                if (current ==
                    ListLayout.GRID
                ) {
                    ListLayout.LARGE
                } else {
                    ListLayout.GRID
                }
            )
        }
    }

    /** 카드의 북마크(A15): 켜져 있으면 제거, 아니면 그 카드의 스냅샷으로 추가. 끝나면 안내. */
    fun onToggleBookmark(desertionNo: String) {
        viewModelScope.launch {
            val bookmarked = bookmarks.getBookmarksStream().first().any {
                it.animal.desertionNo == desertionNo
            }
            val animal = results.value.items.firstOrNull { it.desertionNo == desertionNo }
            try {
                if (bookmarked) {
                    bookmarks.remove(desertionNo)
                    showMessage(messages.create(uiText(Res.string.bookmark_removed)))
                } else if (animal != null) {
                    bookmarks.add(animal, results.value.fetchedAt)
                    showMessage(messages.create(uiText(Res.string.bookmark_added)))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                val link = config.shareLink(desertionNo).takeIf {
                    animal?.isEndedByDeath() == false
                }
                showMessage(messages.bookmarkSaveFailed(config.isWeb, link))
            }
        }
    }

    /** 보여 준 안내([id])가 지금 것일 때만 지운다(F3). */
    fun onMessageShown(id: Long) {
        val current = local.value.message
        if (current?.id != id) return
        if (current == RecoveryNotice) bookmarks.dismissRecoveryNotice()
        local.update { it.copy(message = it.message.clearIfShown(id)) }
    }

    /** 스낵바 버튼. 다시 시도는 여기서, 북마크 보기는 화면이 탐색한다. */
    fun onMessageAction(action: MessageAction, id: Long) {
        onMessageShown(id)
        if (action == MessageAction.RETRY) retryLastAction()
    }

    /** 공식 사이트를 열지 못했으면 안내. */
    fun onExternalActionResult(opened: Boolean) {
        if (!opened) showMessage(messages.create(uiText(Res.string.external_open_failed)))
    }

    /** [MessageAction.COPY_LINK]의 결과. */
    fun onLinkCopied(feedback: CopyFeedback) {
        messages.linkCopied(feedback)?.let(::showMessage)
    }

    private fun loadMore() {
        local.update { it.copy(lastAction = LastAction.LOAD_MORE) }
        viewModelScope.launch { animals.loadMore() }
    }

    private fun showMessage(message: UiMessage) {
        local.update { it.copy(message = message) }
    }

    private suspend fun startFirstSearch() {
        val r = results.value
        val neverFetched = r.fetchedAt == null && r.loading == LoadState.IDLE && r.error == null
        if (!neverFetched || r.items.isNotEmpty()) return
        val filter = settings.getSettingsStream().first().lastFilter ?: SearchFilter()
        local.update { it.copy(lastAction = LastAction.SEARCH) }
        animals.search(filter)
    }

    private suspend fun saveSuccessfulFilters() {
        results
            .filter { it.loading == LoadState.IDLE && it.fetchedAt != null }
            .map { it.filter }
            .distinctUntilChanged()
            .collect { filter ->
                try {
                    if (settings.getSettingsStream().first().lastFilter != filter) {
                        settings.saveLastFilter(filter)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // 저장 실패는 다음 성공 때 다시 시도된다(조건이 같으면 건너뛴다)
                }
            }
    }

    /** 북마크 파일이 깨져 비웠으면 시작 화면에서 한 번 알린다(B11). 보인 뒤 [onMessageShown]이 끈다. */
    private suspend fun watchRecovery() {
        bookmarks.getRecoveredFromCorruptionStream().collect { recovered ->
            if (recovered && local.value.message == null) showMessage(RecoveryNotice)
        }
    }

    private suspend fun watchErrors() {
        results.collect { r ->
            val error = r.error ?: return@collect
            if (r.errorId == handledErrorId) return@collect
            handledErrorId = r.errorId
            val message = when {
                error is ApiError.TooManyResults -> messages.create(error.toUiText(config.isDebug))

                // 결과가 비었으면 한 화면 오류가, 다음 페이지 실패는 끝 행이 알린다
                r.items.isEmpty() || local.value.lastAction == LastAction.LOAD_MORE -> null

                else -> messages.create(
                    text = error.toUiText(config.isDebug),
                    action = MessageAction.RETRY.takeIf { error.canRetry() }
                )
            }
            message?.let(::showMessage)
        }
    }

    private fun buildState(
        r: SearchResults,
        bookmarked: Set<String>,
        layout: ListLayout,
        endpoint: ApiEndpoint,
        local: Local,
        today: LocalDate,
    ): AnimalListUiState {
        val error = r.error?.takeUnless { it is ApiError.TooManyResults }
        val hasItems = r.items.isNotEmpty()
        val stoppedEarly = r.loading == LoadState.IDLE && r.canContinue()
        val waitingFirst = !hasItems &&
            (r.loading != LoadState.IDLE || (r.fetchedAt == null && r.error == null))
        // 누른 칩이 바로 바뀌어 보이게, 전환 중이면 목표 정렬로 적는다
        val targetSort = r.pendingSort ?: r.sort
        return AnimalListUiState(
            quickFilter = QuickFilter(
                kind = r.filter.kind,
                noticing = r.filter.state == NoticeState.NOTICE ||
                    targetSort == SortOrder.CLOSING_SOON
            ),
            condition = conditionParts(r.filter, targetSort, today),
            sort = r.sort,
            pendingSort = r.pendingSort,
            layout = layout,
            header = if (r.pendingSort == SortOrder.CLOSING_SOON) {
                uiText(Res.string.list_collecting_notices)
            } else {
                r.countText()
            },
            items = r.items.map { it.toCardUi(today, endpoint, it.desertionNo in bookmarked) },
            isInitialLoading = waitingFirst,
            refreshIndicator = when {
                !hasItems -> null
                local.pullRefreshing -> RefreshIndicator.PULL
                r.loading == LoadState.REFRESH -> RefreshIndicator.BAR
                else -> null
            },
            footer = when {
                !hasItems -> ListFooter.None

                r.loading == LoadState.MORE -> ListFooter.Loading

                // 새로고침·정렬이 실패해도 자동 이어 받기는 멈춘다 — 끝에서 멈춘 까닭과 다시 시도를 보인다
                error != null && (local.lastAction == LastAction.LOAD_MORE || stoppedEarly) ->
                    if (error.canRetry()) {
                        ListFooter.Failed(uiText(Res.string.list_load_more_failed), canRetry = true)
                    } else {
                        ListFooter.Failed(error.toUiText(config.isDebug), canRetry = false)
                    }

                !r.hasMore && r.loading == LoadState.IDLE && r.fetchedAt != null -> ListFooter.End

                else -> ListFooter.None
            },
            fullScreen = when {
                hasItems || waitingFirst -> null

                error != null -> FullScreenState.Error(
                    error.toUiText(config.isDebug),
                    error.canRetry()
                )

                else -> emptyState(r.filter)
            },
            message = local.message,
            isDefaultDateWindow = r.filter.dateFrom == null && r.filter.dateTo == null,
            queryKey = "${r.sort.name}|${r.filter}"
        )
    }

    /** 결과 수. 마감 임박순은 공고중만 센다. */
    private fun SearchResults.countText(): UiText? {
        val total = totalCount ?: return null
        if (sort == SortOrder.CLOSING_SOON) {
            return uiText(Res.string.list_noticing_count, formatCount(total))
        }
        // 받은 쪽에서 뺀 사망 종료만큼 줄인다 — 보이는 카드 수보다 작아지지 않는다(5d)
        val shown = (total - hidden.size).coerceAtLeast(items.size)
        // 아직 받지 않은 쪽의 사망 종료는 셀 수 없다 — 큰 수는 어림으로 적는다
        return if (hasMore && !filter.showsEndedByDeath && shown >= ABOUT_COUNT_FROM) {
            uiText(Res.string.list_total_count_about, formatCount(shown / 100 * 100))
        } else {
            pluralText(Res.plurals.list_total_count, shown, formatCount(shown))
        }
    }
}

/** 0건 화면. 시/도보다 좁게 골랐으면 넓힐 곳을 같이 준다. */
private fun emptyState(filter: SearchFilter): FullScreenState {
    val narrow = filter.sigunguCode != null || filter.shelterRegNo != null
    val name = regionName(filter).takeIf { narrow } ?: return FullScreenState.Empty
    return FullScreenState.EmptyRegion(name, filter.sidoName.takeIf { filter.sidoCode != null })
}
