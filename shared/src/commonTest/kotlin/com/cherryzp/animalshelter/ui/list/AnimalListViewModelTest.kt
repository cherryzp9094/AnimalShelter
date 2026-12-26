package com.cherryzp.animalshelter.ui.list

import androidx.lifecycle.ViewModel
import com.cherryzp.animalshelter.data.api.ApiEndpoint
import com.cherryzp.animalshelter.data.api.ApiError
import com.cherryzp.animalshelter.data.api.EndpointSelector
import com.cherryzp.animalshelter.data.repository.BookmarkRepository
import com.cherryzp.animalshelter.data.repository.LoadState
import com.cherryzp.animalshelter.data.repository.SearchResults
import com.cherryzp.animalshelter.data.repository.Settings
import com.cherryzp.animalshelter.di.AppConfig
import com.cherryzp.animalshelter.fake.FakeAnimalRepository
import com.cherryzp.animalshelter.fake.FakeBookmarkRepository
import com.cherryzp.animalshelter.fake.FakeSettingsRepository
import com.cherryzp.animalshelter.fake.testAnimal
import com.cherryzp.animalshelter.fake.testAnimals
import com.cherryzp.animalshelter.model.Animal
import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.ListLayout
import com.cherryzp.animalshelter.model.NoticeState
import com.cherryzp.animalshelter.model.SearchFilter
import com.cherryzp.animalshelter.model.SortOrder
import com.cherryzp.animalshelter.platform.CopyFeedback
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.bookmark_added
import com.cherryzp.animalshelter.resources.bookmark_removed
import com.cherryzp.animalshelter.resources.bookmark_save_blocked
import com.cherryzp.animalshelter.resources.bookmark_save_failed
import com.cherryzp.animalshelter.resources.condition_all_regions
import com.cherryzp.animalshelter.resources.date_default
import com.cherryzp.animalshelter.resources.error_network
import com.cherryzp.animalshelter.resources.error_quota
import com.cherryzp.animalshelter.resources.list_load_more_failed
import com.cherryzp.animalshelter.resources.list_noticing_count
import com.cherryzp.animalshelter.resources.list_total_count
import com.cherryzp.animalshelter.resources.list_total_count_about
import com.cherryzp.animalshelter.resources.share_copied
import com.cherryzp.animalshelter.resources.sort_too_many
import com.cherryzp.animalshelter.testing.FakeClock
import com.cherryzp.animalshelter.testing.content
import com.cherryzp.animalshelter.testing.runMainTest
import com.cherryzp.animalshelter.ui.common.MessageAction
import com.cherryzp.animalshelter.ui.common.UiMessage
import com.cherryzp.animalshelter.ui.common.pluralText
import com.cherryzp.animalshelter.ui.common.uiText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle

/** 목록 ViewModel(브리핑 3a A7~A16, 8절 완료 기준). Fake Repository만 쓴다. */
class AnimalListViewModelTest {
    private val clock = FakeClock()
    private val fetched = Instant.parse("2026-11-04T00:50:00Z")
    private val created = mutableListOf<ViewModel>()

    private fun runVmTest(block: suspend TestScope.() -> Unit) = runMainTest({ created }, block)

    private inner class Env(
        initial: SearchResults = SearchResults(),
        settings: Settings = Settings(),
        val bookmarks: BookmarkRepository = FakeBookmarkRepository(),
        isDebug: Boolean = false,
        config: AppConfig = AppConfig(ApiEndpoint.Fixture, isDebug, "test"),
    ) {
        val animals = FakeAnimalRepository(initial)
        val settings = FakeSettingsRepository(settings)
        val vm = AnimalListViewModel(
            animals = animals,
            bookmarks = bookmarks,
            settings = this.settings,
            endpoints = EndpointSelector(AppConfig(ApiEndpoint.Fixture, isDebug, "test")) {
                this.settings.settings.value.endpointOverride
            },
            clock = clock,
            config = config
        )
        val state get() = vm.uiState.value

        init {
            created += vm
        }
    }

    /** 받은 결과(최신순, 다음 페이지 있음). */
    private fun loaded(
        items: List<Animal> = testAnimals(3),
        filter: SearchFilter = SearchFilter(),
        sort: SortOrder = SortOrder.LATEST,
        hasMore: Boolean = true,
        totalCount: Int? = 90,
    ) = SearchResults(
        filter = filter,
        sort = sort,
        items = items,
        totalCount = totalCount,
        pageNo = 1,
        hasMore = hasMore,
        fetchedAt = fetched
    )

    private fun TestScope.subscribe(env: Env) {
        backgroundScope.launch { env.vm.uiState.collect {} }
        advanceUntilIdle()
    }

    @Test
    fun `첫 검색은 마지막 조건을 쓰고 없으면 기본 조건`() = runVmTest {
        val last = SearchFilter(kind = AnimalKind.CAT, sidoCode = "6110000", sidoName = "서울특별시")
        val withLast = Env(settings = Settings(lastFilter = last))
        val withoutLast = Env()
        advanceUntilIdle()

        assertEquals(listOf(last), withLast.animals.searchCalls)
        assertEquals(listOf(SearchFilter()), withoutLast.animals.searchCalls)
    }

    @Test
    fun `결과가 이미 있거나 받는 중이면 다시 검색하지 않는다`() = runVmTest {
        val done = Env(initial = loaded())
        val loading = Env(initial = SearchResults(loading = LoadState.INITIAL))
        advanceUntilIdle()

        assertTrue(done.animals.searchCalls.isEmpty())
        assertTrue(loading.animals.searchCalls.isEmpty())
    }

    @Test
    fun `받는 데 성공한 조건만 한 번 저장한다`() = runVmTest {
        val f1 = SearchFilter(sidoCode = "6110000", sidoName = "서울특별시")
        val env = Env(initial = SearchResults(filter = f1, loading = LoadState.INITIAL))
        advanceUntilIdle()
        env.animals.results.value =
            SearchResults(filter = f1, error = ApiError.Network, errorId = 1)
        advanceUntilIdle()
        assertTrue(env.settings.savedFilters.isEmpty())

        env.animals.results.value = loaded(filter = f1)
        advanceUntilIdle()
        env.animals.results.value = loaded(filter = f1, items = testAnimals(4))
        advanceUntilIdle()

        assertEquals(listOf(f1), env.settings.savedFilters)
    }

    @Test
    fun `저장값과 같은 조건은 다시 저장하지 않는다`() = runVmTest {
        val f1 = SearchFilter(sidoCode = "6110000")
        val env = Env(initial = loaded(filter = f1), settings = Settings(lastFilter = f1))
        advanceUntilIdle()

        assertTrue(env.settings.savedFilters.isEmpty())
    }

    @Test
    fun `정렬 선택은 Repository에 넘기고 전환 중에는 목표를 체크하고 상단 선`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        env.vm.onSortSelected(SortOrder.CLOSING_SOON)
        advanceUntilIdle()
        env.animals.results.value =
            loaded().copy(loading = LoadState.REFRESH, pendingSort = SortOrder.CLOSING_SOON)
        advanceUntilIdle()

        assertEquals(listOf(SortOrder.CLOSING_SOON), env.animals.sortCalls)
        assertEquals(SortOrder.LATEST, env.state.sort)
        assertEquals(SortOrder.CLOSING_SOON, env.state.pendingSort)
        assertEquals(RefreshIndicator.BAR, env.state.refreshIndicator)

        // 전환 중에 보이는 정렬을 고르면 그대로 넘긴다(취소는 Repository가 한다)
        env.vm.onSortSelected(SortOrder.LATEST)
        advanceUntilIdle()
        assertEquals(listOf(SortOrder.CLOSING_SOON, SortOrder.LATEST), env.animals.sortCalls)
    }

    @Test
    fun `빠른 축종 칩은 축종만 바꾸고 품종은 비운다, 같은 칩은 다시 검색하지 않는다`() = runVmTest {
        val filter = SearchFilter(
            kind = AnimalKind.CAT,
            kindCode = "000116",
            kindName = "한국 고양이",
            state = NoticeState.NOTICE,
            sidoCode = "6110000"
        )
        val env = Env(initial = loaded().copy(filter = filter))
        advanceUntilIdle()

        env.vm.onQuickKind(AnimalKind.CAT)
        advanceUntilIdle()
        assertEquals(emptyList(), env.animals.searchCalls)

        env.vm.onQuickKind(AnimalKind.DOG)
        advanceUntilIdle()
        assertEquals(
            listOf(filter.copy(kind = AnimalKind.DOG, kindCode = null, kindName = null)),
            env.animals.searchCalls
        )
    }

    @Test
    fun `공고중 칩은 상태를 공고중과 전체로 오간다`() = runVmTest {
        val off = Env(initial = loaded())
        advanceUntilIdle()
        off.vm.onToggleNoticing()
        advanceUntilIdle()
        assertEquals(NoticeState.NOTICE, off.animals.searchCalls.single().state)

        val on = Env(initial = loaded().copy(filter = SearchFilter(state = NoticeState.NOTICE)))
        advanceUntilIdle()
        on.vm.onToggleNoticing()
        advanceUntilIdle()
        assertEquals(NoticeState.ALL, on.animals.searchCalls.single().state)
        assertEquals(emptyList(), on.animals.sortCalls)
    }

    @Test
    fun `마감 임박순에서 공고중 칩을 끄면 최신순으로 돌아가고, 상태를 골랐을 때만 다시 검색한다`() = runVmTest {
        val closing = loaded(sort = SortOrder.CLOSING_SOON, hasMore = false)
        val all = Env(initial = closing)
        subscribe(all)
        assertEquals(QuickFilter(noticing = true), all.state.quickFilter)
        all.vm.onToggleNoticing()
        advanceUntilIdle()
        assertEquals(listOf(SortOrder.LATEST), all.animals.sortCalls)
        assertEquals(emptyList(), all.animals.searchCalls)

        val notice = Env(
            initial = closing.copy(filter = SearchFilter(state = NoticeState.NOTICE))
        )
        advanceUntilIdle()
        notice.vm.onToggleNoticing()
        advanceUntilIdle()
        assertEquals(listOf(SortOrder.LATEST), notice.animals.sortCalls)
        assertEquals(NoticeState.ALL, notice.animals.searchCalls.single().state)
    }

    @Test
    fun `자동 다음 페이지는 최신순·다음 있음·오류 없음·로딩 없음일 때만`() = runVmTest {
        val cases = listOf(
            loaded() to 1,
            loaded(sort = SortOrder.CLOSING_SOON) to 0,
            loaded(hasMore = false) to 0,
            loaded().copy(error = ApiError.Network, errorId = 3) to 0,
            loaded().copy(loading = LoadState.MORE) to 0,
            loaded().copy(loading = LoadState.REFRESH) to 0,
            // 5,000건 초과 안내 뒤 최신순 목록은 이어 받는다
            loaded().copy(error = ApiError.TooManyResults(7544), errorId = 4) to 1
        )
        for ((results, expected) in cases) {
            val env = Env(initial = results)
            advanceUntilIdle()
            env.vm.onNearEnd()
            advanceUntilIdle()
            assertEquals(expected, env.animals.loadMoreCalls, results.toString())
        }
    }

    @Test
    fun `새 errorId마다 스낵바 한 번, 보여 주면 지운다`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)
        env.vm.onRefresh(byPull = false)
        advanceUntilIdle()

        env.animals.results.value = loaded().copy(error = ApiError.Network, errorId = 1)
        advanceUntilIdle()
        assertEquals(
            UiMessage(uiText(Res.string.error_network), MessageAction.RETRY),
            env.state.message.content()
        )

        env.vm.onMessageShown(env.state.message!!.id)
        env.animals.results.value =
            loaded(items = testAnimals(4)).copy(error = ApiError.Network, errorId = 1)
        advanceUntilIdle()
        assertNull(env.state.message) // 같은 오류는 다시 알리지 않는다

        env.animals.results.value = loaded().copy(error = ApiError.Network, errorId = 2)
        advanceUntilIdle()
        assertEquals(uiText(Res.string.error_network), env.state.message?.text)
    }

    @Test
    fun `한도 초과로 다음 페이지가 실패하면 끝 행은 버튼 없이 그 오류 문구(F7)`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        env.vm.onNearEnd()
        advanceUntilIdle()
        env.animals.results.value = loaded().copy(error = ApiError.Gateway("22", null), errorId = 1)
        advanceUntilIdle()

        assertEquals(
            ListFooter.Failed(uiText(Res.string.error_quota), canRetry = false),
            env.state.footer
        )
        assertNull(env.state.message)
    }

    @Test
    fun `만들 때 남아 있던 오류는 알리지 않는다`() = runVmTest {
        val env = Env(initial = loaded().copy(error = ApiError.Network, errorId = 9))
        subscribe(env)

        assertNull(env.state.message)
    }

    @Test
    fun `다시 시도는 마지막 동작이 다음 페이지면 다음 페이지, 아니면 새로고침`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        env.vm.onNearEnd()
        advanceUntilIdle()
        env.animals.results.value = loaded().copy(error = ApiError.Network, errorId = 1)
        advanceUntilIdle()
        assertEquals(
            ListFooter.Failed(uiText(Res.string.list_load_more_failed), canRetry = true),
            env.state.footer
        )
        assertNull(env.state.message) // 다음 페이지 실패는 끝 행이 알린다
        env.vm.onRetry()
        advanceUntilIdle()
        assertEquals(2, env.animals.loadMoreCalls)

        env.vm.onRefresh(byPull = true)
        advanceUntilIdle()
        env.vm.onMessageAction(MessageAction.RETRY, id = 0)
        advanceUntilIdle()
        assertEquals(2, env.animals.refreshCalls)
    }

    @Test
    fun `보던 목록에서 새로고침이 실패하면 끝 행이 알리고 다시 시도는 이어 받는다`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        env.vm.onRefresh(byPull = true)
        advanceUntilIdle()
        env.animals.results.value = loaded().copy(error = ApiError.Network, errorId = 1)
        advanceUntilIdle()
        assertEquals(
            ListFooter.Failed(uiText(Res.string.list_load_more_failed), canRetry = true),
            env.state.footer
        )

        env.vm.onRetry()
        advanceUntilIdle()
        assertEquals(1, env.animals.loadMoreCalls)
        assertEquals(1, env.animals.refreshCalls)
    }

    @Test
    fun `북마크에 담으면 목록을 받은 시각을 적는다`() = runVmTest {
        val bookmarks = FakeBookmarkRepository()
        val env = Env(initial = loaded(), bookmarks = bookmarks)
        subscribe(env)

        env.vm.onToggleBookmark(testAnimals(3).first().desertionNo)
        advanceUntilIdle()

        assertEquals(fetched, bookmarks.bookmarks.value.single().fetchedAt)
    }

    @Test
    fun `5000건 초과는 sort_too_many 안내만(동작 없음)`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        env.vm.onSortSelected(SortOrder.CLOSING_SOON)
        advanceUntilIdle()
        env.animals.results.value =
            loaded().copy(error = ApiError.TooManyResults(7544), errorId = 1)
        advanceUntilIdle()

        assertEquals(
            UiMessage(uiText(Res.string.sort_too_many), action = null),
            env.state.message.content()
        )
        assertEquals(SortOrder.LATEST, env.state.sort)
        assertNull(env.state.fullScreen)
    }

    @Test
    fun `북마크 토글은 추가·제거 안내`() = runVmTest {
        val bookmarks = FakeBookmarkRepository()
        val animal = testAnimal(desertionNo = "450650202600001")
        val env = Env(initial = loaded(items = listOf(animal)), bookmarks = bookmarks)
        subscribe(env)

        env.vm.onToggleBookmark(animal.desertionNo)
        advanceUntilIdle()
        assertEquals(listOf(animal), bookmarks.addCalls)
        assertEquals(uiText(Res.string.bookmark_added), env.state.message?.text)
        assertTrue(env.state.items.single().isBookmarked)

        env.vm.onToggleBookmark(animal.desertionNo)
        advanceUntilIdle()
        assertEquals(listOf(animal.desertionNo), bookmarks.removeCalls)
        assertEquals(uiText(Res.string.bookmark_removed), env.state.message?.text)
    }

    @Test
    fun `북마크 쓰기 실패는 안내`() = runVmTest {
        val failing = object : BookmarkRepository by FakeBookmarkRepository() {
            override suspend fun add(animal: Animal, fetchedAt: Instant?) = error("쓰기 실패")
        }
        val env = Env(initial = loaded(), bookmarks = failing)
        subscribe(env)

        env.vm.onToggleBookmark(env.animals.results.value.items.first().desertionNo)
        advanceUntilIdle()

        assertEquals(uiText(Res.string.bookmark_save_failed), env.state.message?.text)
    }

    @Test
    fun `브라우저에서 북마크 쓰기 실패는 까닭과 그 공고의 링크`() = runVmTest {
        val failing = object : BookmarkRepository by FakeBookmarkRepository() {
            override suspend fun add(animal: Animal, fetchedAt: Instant?) = error("쓰기 실패")
        }
        val config = AppConfig(
            endpoint = ApiEndpoint.Fixture,
            isDebug = false,
            versionName = "test",
            shareBaseUrl = "https://example.test/",
            isWeb = true
        )
        val env = Env(initial = loaded(), bookmarks = failing, config = config)
        subscribe(env)
        val no = env.animals.results.value.items.first().desertionNo

        env.vm.onToggleBookmark(no)
        advanceUntilIdle()

        val message = env.state.message
        assertEquals(uiText(Res.string.bookmark_save_blocked), message?.text)
        assertEquals(MessageAction.COPY_LINK, message?.action)
        assertEquals("https://example.test/a/$no", message?.link)
        env.vm.onLinkCopied(CopyFeedback.NEEDS_APP_MESSAGE)
        advanceUntilIdle()
        assertEquals(uiText(Res.string.share_copied), env.state.message?.text)
    }

    @Test
    fun `보기 전환은 설정에 저장하고 상태에 보인다`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        env.vm.onToggleLayout()
        advanceUntilIdle()

        assertEquals(ListLayout.LARGE, env.settings.settings.value.listLayout)
        assertEquals(ListLayout.LARGE, env.state.layout)
    }

    @Test
    fun `기본은 모든 동물 칩과 전국·최근 1개월 요약`() = runVmTest {
        val env = Env(initial = loaded())
        subscribe(env)

        assertEquals(QuickFilter(kind = null, noticing = false), env.state.quickFilter)
        assertEquals(
            listOf(uiText(Res.string.condition_all_regions), uiText(Res.string.date_default)),
            env.state.condition
        )
    }

    @Test
    fun `헤더는 쉼표 숫자(남은 쪽이 있으면 어림), 마감 임박순이면 공고중 n마리, 모르면 없음`() = runVmTest {
        val latest = Env(initial = loaded(totalCount = 7544)).also { subscribe(it) }
        val complete =
            Env(initial = loaded(totalCount = 7544, hasMore = false)).also { subscribe(it) }
        val closing = Env(
            initial = loaded(sort = SortOrder.CLOSING_SOON, totalCount = 1234, hasMore = false)
        )
            .also { subscribe(it) }
        val unknown = Env(initial = loaded(totalCount = null)).also { subscribe(it) }

        // 뒤쪽 사망 종료를 아직 셀 수 없으면 어림수, 다 받았으면 정확한 수
        assertEquals(uiText(Res.string.list_total_count_about, "7,500"), latest.state.header)
        assertEquals(pluralText(Res.plurals.list_total_count, 7544, "7,544"), complete.state.header)
        assertEquals(uiText(Res.string.list_noticing_count, "1,234"), closing.state.header)
        assertNull(unknown.state.header)
    }

    @Test
    fun `디버그 Relay 덮어쓰기면 사진이 중계 img로, 지우면 원본`() = runVmTest {
        val env = Env(
            initial = loaded(items = listOf(testAnimal())),
            settings = Settings(endpointOverride = ApiEndpoint.Relay("http://10.0.2.2:8788")),
            isDebug = true
        )
        subscribe(env)
        assertEquals(
            "http://10.0.2.2:8788/img/shelter/2026/10/a.jpg",
            env.state.items.single().photoUrl
        )

        env.settings.setEndpointOverride(null)
        advanceUntilIdle()
        assertEquals(testAnimal().photos.single(), env.state.items.single().photoUrl)
    }

    @Test
    fun `좁은 지역에서 0건이면 다른 조건은 두고 시도로 넓힌다`() = runVmTest {
        val filter = SearchFilter(
            kind = AnimalKind.CAT,
            sidoCode = "6410000",
            sidoName = "경기도",
            sigunguCode = "5550000",
            sigunguName = "권선구",
            shelterRegNo = "1",
            shelterName = "보호소"
        )
        val none = loaded(items = emptyList(), totalCount = 0, hasMore = false)
        val env = Env(initial = none.copy(filter = filter)).also { subscribe(it) }

        assertEquals(FullScreenState.EmptyRegion("보호소", "경기도"), env.state.fullScreen)
        env.vm.onWidenRegion()
        advanceUntilIdle()
        assertEquals(
            SearchFilter(kind = AnimalKind.CAT, sidoCode = "6410000", sidoName = "경기도"),
            env.animals.searchCalls.last()
        )
    }

    @Test
    fun `시도만 골랐으면 그대로, 시도 없이 보호소만 골랐으면 전국으로`() = runVmTest {
        val none = loaded(items = emptyList(), totalCount = 0, hasMore = false)
        val sido = SearchFilter(sidoCode = "6410000", sidoName = "경기도")
        val shelter = SearchFilter(shelterRegNo = "1", shelterName = "보호소")
        val wide = Env(initial = none.copy(filter = sido)).also { subscribe(it) }
        val only = Env(initial = none.copy(filter = shelter)).also { subscribe(it) }

        assertEquals(FullScreenState.Empty, wide.state.fullScreen)
        assertEquals(FullScreenState.EmptyRegion("보호소", null), only.state.fullScreen)
    }

    @Test
    fun `빈 결과·오류·첫 로딩·끝 행`() = runVmTest {
        val empty = Env(initial = loaded(items = emptyList(), totalCount = 0, hasMore = false))
            .also { subscribe(it) }
        val failed = Env(initial = SearchResults(error = ApiError.Gateway("22", null), errorId = 1))
            .also { subscribe(it) }
        val first = Env(initial = SearchResults(loading = LoadState.INITIAL)).also { subscribe(it) }
        val end = Env(initial = loaded(hasMore = false)).also { subscribe(it) }

        assertEquals(FullScreenState.Empty, empty.state.fullScreen)
        val error = failed.state.fullScreen as FullScreenState.Error
        assertEquals(false, error.canRetry)
        assertTrue(first.state.isInitialLoading)
        assertNull(first.state.fullScreen)
        assertEquals(ListFooter.End, end.state.footer)
    }

    @Test
    fun `조건이나 정렬이 바뀌면 queryKey가 바뀐다`() = runVmTest {
        val env = Env(initial = loaded()).also { subscribe(it) }
        val first = env.state.queryKey

        env.animals.results.value = loaded(items = testAnimals(5))
        advanceUntilIdle()
        assertEquals(first, env.state.queryKey) // 같은 조건의 새로고침·다음 페이지는 그대로

        env.animals.results.value = loaded(filter = SearchFilter(kind = AnimalKind.CAT))
        advanceUntilIdle()
        val second = env.state.queryKey
        assertTrue(first != second)

        env.animals.results.value =
            loaded(filter = SearchFilter(kind = AnimalKind.CAT), sort = SortOrder.CLOSING_SOON)
        advanceUntilIdle()
        assertTrue(second != env.state.queryKey)
    }

    // ── 5d: 머리 건수 — 받은 쪽에서 뺀 사망 종료만큼 줄인다(U1~U3) ──

    private fun dead(no: String) = testAnimal(desertionNo = no, processState = "종료(자연사)")

    @Test
    fun `최신순 머리는 totalCount에서 숨긴 수를 뺀다(5d U1)`() = runVmTest {
        val env = Env(
            initial = loaded(items = testAnimals(10), totalCount = 45)
                .copy(hidden = listOf(dead("D1"), dead("D2"), dead("D3")))
        ).also { subscribe(it) }

        assertEquals(pluralText(Res.plurals.list_total_count, 42, "42"), env.state.header)
    }

    @Test
    fun `머리는 보이는 카드 수보다 작아지지 않는다(5d U2)`() = runVmTest {
        val env = Env(
            initial = loaded(items = testAnimals(4), totalCount = 5)
                .copy(hidden = listOf(dead("D1"), dead("D2"), dead("D3")))
        ).also { subscribe(it) }

        assertEquals(pluralText(Res.plurals.list_total_count, 4, "4"), env.state.header)
    }

    @Test
    fun `마감 임박순 머리는 그대로 totalCount(5d U3)`() = runVmTest {
        val env = Env(
            initial = loaded(
                items = testAnimals(3),
                sort = SortOrder.CLOSING_SOON,
                totalCount = 3,
                hasMore = false
            ).copy(hidden = listOf(dead("D1")))
        ).also { subscribe(it) }

        assertEquals(uiText(Res.string.list_noticing_count, "3"), env.state.header)
    }
}
