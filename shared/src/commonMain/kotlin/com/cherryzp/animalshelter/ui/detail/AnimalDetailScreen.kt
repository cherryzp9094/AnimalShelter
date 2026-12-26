package com.cherryzp.animalshelter.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cherryzp.animalshelter.navigation.PhotoViewerKey
import com.cherryzp.animalshelter.navigation.ShelterInfoKey
import com.cherryzp.animalshelter.platform.ExternalActions
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.a11y_loading
import com.cherryzp.animalshelter.resources.action_back
import com.cherryzp.animalshelter.resources.action_call
import com.cherryzp.animalshelter.resources.action_call_shelter
import com.cherryzp.animalshelter.resources.action_go_to_list
import com.cherryzp.animalshelter.resources.action_official_site
import com.cherryzp.animalshelter.resources.action_other_animals
import com.cherryzp.animalshelter.resources.action_retry
import com.cherryzp.animalshelter.resources.action_share
import com.cherryzp.animalshelter.resources.action_shelter_info
import com.cherryzp.animalshelter.resources.app_name
import com.cherryzp.animalshelter.resources.detail_hidden
import com.cherryzp.animalshelter.resources.detail_not_found
import com.cherryzp.animalshelter.resources.detail_notice_gone
import com.cherryzp.animalshelter.resources.detail_notice_not_refreshed
import com.cherryzp.animalshelter.resources.error_network
import com.cherryzp.animalshelter.resources.link_entry_about
import com.cherryzp.animalshelter.resources.logo_white
import com.cherryzp.animalshelter.resources.notice_until
import com.cherryzp.animalshelter.resources.shelter_no_tel
import com.cherryzp.animalshelter.ui.common.BookmarkToggleButton
import com.cherryzp.animalshelter.ui.common.BottomBar
import com.cherryzp.animalshelter.ui.common.BottomBarButtonHeight
import com.cherryzp.animalshelter.ui.common.CenteredLoading
import com.cherryzp.animalshelter.ui.common.FullCorner
import com.cherryzp.animalshelter.ui.common.FullScreenMessage
import com.cherryzp.animalshelter.ui.common.LocalReducedMotion
import com.cherryzp.animalshelter.ui.common.MessageAction
import com.cherryzp.animalshelter.ui.common.MessageSnackbarEffect
import com.cherryzp.animalshelter.ui.common.OFFICIAL_SITE_URL
import com.cherryzp.animalshelter.ui.common.PART_SEPARATOR
import com.cherryzp.animalshelter.ui.common.TestTags
import com.cherryzp.animalshelter.ui.common.WordText
import com.cherryzp.animalshelter.ui.common.innerFocusRing
import com.cherryzp.animalshelter.ui.common.isHeightCompact
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.common.progressName
import com.cherryzp.animalshelter.ui.common.rememberPanePagerState
import com.cherryzp.animalshelter.ui.common.rememberTopScrollState
import com.cherryzp.animalshelter.ui.common.resolve
import com.cherryzp.animalshelter.ui.common.uiText
import com.cherryzp.animalshelter.ui.preview.PreviewData
import com.cherryzp.animalshelter.ui.theme.AnimalShelterTheme
import com.cherryzp.animalshelter.ui.theme.TABULAR_NUMBERS
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource

/** 이 폭부터 2단(브리핑 B4 — 칸이 받은 폭). */
private val TwoColumnMinWidth = 600.dp

/** 상단 바 제목(D6)의 나타남·사라짐(emil 점검 — 사라짐이 더 빠르게). */
private const val TITLE_FADE_IN_MILLIS = 150
private const val TITLE_FADE_OUT_MILLIS = 100

/** 2단에서 바 제목을 보이는 스크롤 겹침 — `TopAppBar`가 `scrolledContainerColor`로 바꾸는 조건과 같다(R9). */
private const val TITLE_OVERLAP_THRESHOLD = 0.01f

/** 본문 최대 폭(06 4.2). */
private val ContentMaxWidth = 840.dp

/** 사진 틀 최대 폭과, 창이 낮아도 지킬 높이. */
private val PhotoMaxSide = 480.dp
private val PhotoMinHeight = 216.dp
private val PhotoMinHeightBeside = 140.dp

/** 사진 말고 첫 화면에 남길 높이: 이름 묶음(사진 줄 단추·이름·특징 두 줄·상태 상자), 가로 폰은 사진 줄 단추만. */
private val HeaderReserve = 284.dp
private val PagerReserve = 84.dp
private val EntryLineReserve = 40.dp

/** 2단 왼쪽 열: 40%, 280~420dp. */
private const val LEFT_COLUMN_FRACTION = 0.4f
private val LeftColumnMin = 280.dp
private val LeftColumnMax = 420.dp

/**
 * 상세 화면(ViewModel을 받아 상태를 모은다, P2). 전화·지도·복사는 여기서 부르고 결과만 ViewModel에 알린다(B3).
 * @param showBack 목록 칸이 같이 보이면 false(B5 — 두 칸에서 뒤로 화살표 금지)
 * @param fromLink 공유 링크·주소로 바로 들어왔다 — 뒤로 화살표 대신 로고와 이름, 어떤 곳인지 한 줄
 */
@Composable
fun AnimalDetailScreen(
    viewModel: AnimalDetailViewModel,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenPhoto: (PhotoViewerKey) -> Unit,
    onOpenShelter: (ShelterInfoKey) -> Unit,
    onGoToList: () -> Unit,
    onOpenContact: (noticeNo: String?) -> Unit,
    modifier: Modifier = Modifier,
    fromLink: Boolean = false,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail
    val title = detail?.titleParts?.map { it.resolve() }?.joinToString(PART_SEPARATOR)
    // 공유 문구는 화면이 푼다(P4, S3) — ViewModel은 결과만 받는다
    val noticeUntil = detail?.noticeEnd?.let { stringResource(Res.string.notice_until, it) }
    AnimalDetailScreen(
        state = state,
        showBack = showBack,
        onBack = onBack,
        onToggleBookmark = viewModel::onToggleBookmark,
        onRetry = viewModel::onRetry,
        onGoToList = onGoToList,
        onOpenPhoto = { index ->
            if (detail != null) {
                onOpenPhoto(PhotoViewerKey(detail.desertionNo, index, detail.photoOriginals, title))
            }
        },
        onOpenShelter = {
            val shelter = detail?.shelter
            val regNo = shelter?.regNo
            if (regNo != null) {
                onOpenShelter(ShelterInfoKey(regNo, shelter.name, shelter.tel, shelter.address))
            }
        },
        onDial = { viewModel.onExternalActionResult(ExternalActions.dial(it)) },
        onOpenMap = {
            viewModel.onExternalActionResult(ExternalActions.openMap(it.lat, it.lng, it.label))
        },
        onCopyAddress = { ExternalActions.copyText(it, viewModel::onCopyResult) },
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
        onOpenContact = { onOpenContact(detail?.noticeNo) },
        onShare = {
            val url = state.shareUrl
            if (detail != null && title != null && url != null) {
                val text = shareText(title, detail.shelterLine, noticeUntil)
                ExternalActions.share(title, text, url, viewModel::onShareResult)
            }
        },
        fromLink = fromLink,
        modifier = modifier
    )
}

/** 상세 화면(상태만 — `@Preview`·UI 테스트). 03 2.3, 브리핑 B4~B6. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalDetailScreen(
    state: AnimalDetailUiState,
    showBack: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onRetry: () -> Unit,
    onGoToList: () -> Unit,
    onOpenPhoto: (index: Int) -> Unit,
    onOpenShelter: () -> Unit,
    onDial: (String) -> Unit,
    onOpenMap: (MapTarget) -> Unit,
    onCopyAddress: (String) -> Unit,
    onMessageShown: (id: Long) -> Unit,
    onMessageAction: (action: MessageAction, id: Long) -> Unit,
    modifier: Modifier = Modifier,
    onShare: () -> Unit = {},
    onOpenOfficialSite: () -> Unit = {},
    onOpenContact: () -> Unit = {},
    fromLink: Boolean = false,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val nameLine = remember { NameLineTracker() }
    // 1단: 품종명 줄이 바 아래로 지나간 뒤(D6). 2단: 바가 스크롤 색으로 바뀌는 순간(R9) — 본문이 짧아 줄이 바 아래로
    // 못 지나가기도 한다. 조건은 TopAppBar가 색을 바꾸는 것과 같다(overlappedFraction > 0.01).
    val showTitle by remember(scrollBehavior) {
        derivedStateOf {
            if (nameLine.twoColumn) {
                scrollBehavior.state.overlappedFraction > TITLE_OVERLAP_THRESHOLD
            } else {
                nameLine.isUnderBar
            }
        }
    }
    MessageSnackbarEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = onMessageShown,
        onAction = onMessageAction
    )
    val detail = state.detail
    val tel = detail?.shelter?.tel

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    // D6: 품종명 줄이 바 아래로 지나간 뒤에만(사진 아래 제목과 겹치지 않게). 2단은 스크롤하면(R9).
                    // 불투명도만 짧게(emil 점검): 나타날 때 150ms ease-out, 사라질 때 100ms — 움직임은 없다.
                    // 모션 줄이기(M2)면 페이드 없이
                    val reducedMotion = LocalReducedMotion.current
                    AnimatedVisibility(
                        visible = showTitle && detail != null,
                        enter = if (reducedMotion) {
                            EnterTransition.None
                        } else {
                            fadeIn(tween(TITLE_FADE_IN_MILLIS, easing = LinearOutSlowInEasing))
                        },
                        exit = if (reducedMotion) {
                            ExitTransition.None
                        } else {
                            fadeOut(tween(TITLE_FADE_OUT_MILLIS))
                        }
                    ) {
                        Text(
                            text = detail?.titleParts?.map { it.resolve() }
                                ?.joinToString(PART_SEPARATOR).orEmpty(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag(TestTags.DETAIL_TITLE)
                        )
                    }
                },
                navigationIcon = {
                    if (showBack && fromLink) {
                        HomeButton(showName = !(showTitle && detail != null), onClick = onGoToList)
                    } else if (showBack) {
                        IconButton(onClick = onBack, modifier = Modifier.innerFocusRing()) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.action_back)
                            )
                        }
                    }
                },
                actions = {
                    if (detail != null) {
                        BookmarkToggleButton(
                            bookmarked = state.isBookmarked,
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag(TestTags.DETAIL_BOOKMARK)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            val canShare = detail != null && state.shareUrl != null
            if (detail != null) {
                DetailBottomBar(
                    tel = tel,
                    onDial = onDial,
                    onOpenShelter = onOpenShelter.takeIf { detail.shelter?.regNo != null },
                    onShare = onShare.takeIf { canShare }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            val error = state.error
            when {
                detail != null -> DetailContent(
                    state = state,
                    detail = detail,
                    nameLine = nameLine,
                    barState = scrollBehavior.state,
                    onOpenPhoto = onOpenPhoto,
                    onOpenShelter = onOpenShelter,
                    onDial = onDial,
                    onOpenMap = onOpenMap,
                    onCopyAddress = onCopyAddress,
                    onOpenContact = onOpenContact,
                    fromLink = showBack && fromLink
                )

                state.isHidden -> FullScreenMessage(
                    text = stringResource(Res.string.detail_hidden),
                    primaryLabel = stringResource(Res.string.action_other_animals),
                    onPrimary = onGoToList
                )

                state.notFound -> FullScreenMessage(
                    text = stringResource(Res.string.detail_not_found),
                    primaryLabel = stringResource(Res.string.action_other_animals),
                    onPrimary = onGoToList
                )

                error != null -> FullScreenMessage(
                    text = error.resolve(),
                    primaryLabel = stringResource(
                        if (state.canRetry) {
                            Res.string.action_retry
                        } else {
                            Res.string.action_official_site
                        }
                    ),
                    onPrimary = if (state.canRetry) onRetry else onOpenOfficialSite
                )

                else -> CenteredLoading()
            }
            if (state.isLoading && detail != null) {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth().align(Alignment.TopCenter)
                        .progressName(stringResource(Res.string.a11y_loading))
                )
            }
        }
    }
}

/**
 * 상세 바 제목(3d D6)을 보일지 정하는 두 위치(루트 좌표, px): 본문 스크롤 영역의 위 끝(= 상단 바 아래 끝)과
 * 요약 품종명 줄의 아래 끝. 스크롤하면 줄의 위치만 바뀐다. 줄이 아직 배치되지 않았으면 무한대라 제목이 없다.
 * [twoColumn]은 본문이 2단인지(본문의 `BoxWithConstraints`가 `SideEffect`로 쓴다 — 2단은 다른 규칙, R9).
 */
@Stable
private class NameLineTracker {
    var viewportTop by mutableFloatStateOf(0f)
    var lineBottom by mutableFloatStateOf(Float.POSITIVE_INFINITY)
    var twoColumn by mutableStateOf(false)

    /** 품종명 줄의 아래 끝이 바 아래로 지나갔는가. */
    val isUnderBar: Boolean get() = lineBottom <= viewportTop
}

/**
 * 하단 고정 바(03 2.3): [보호소에 전화하기 + 번호](이 화면의 하나뿐인 노란 버튼, 60dp) + [공유](둥근 48dp).
 * 번호를 버튼에 적는다 — 전화가 걸리지 않는 컴퓨터에서도 번호를 바로 볼 수 있게. 번호가 없으면 없다고 쓰고
 * [보호소 정보]로 잇는다. 공유 주소가 없으면(사망 종료 등) 공유가 없다.
 */
@Composable
private fun DetailBottomBar(
    tel: String?,
    onDial: (String) -> Unit,
    onOpenShelter: (() -> Unit)?,
    onShare: (() -> Unit)?,
) {
    BottomBar { narrow ->
        if (tel != null) {
            CallButton(
                tel = tel,
                narrow = narrow,
                onClick = { onDial(tel) },
                modifier = Modifier.weight(1f, fill = false)
            )
        } else {
            NoTelNotice(narrow, onOpenShelter, Modifier.weight(1f))
        }
        if (onShare != null) {
            FilledIconButton(
                onClick = onShare,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.outerFocusRing().size(BottomBarButtonHeight)
                    .testTag(TestTags.DETAIL_SHARE)
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = stringResource(Res.string.action_share),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** 전화 버튼. 낮은 창은 한 줄, 좁은 바는 짧은 글자 — 큰 글자에서도 본문을 절반 넘게 가리지 않는다. */
@Composable
private fun CallButton(
    tel: String,
    narrow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = MaterialTheme.typography
    val oneLine = isHeightCompact() && !narrow
    val fullLabel = stringResource(Res.string.action_call_shelter)
    val number = (if (narrow) typography.bodySmall else typography.bodyMedium)
        .copy(fontFeatureSettings = TABULAR_NUMBERS)
    // 좁으면 번호가 알약의 둥근 끝에 닿는다 → 모서리만 줄인다
    val corner = if (narrow) CallButtonNarrowCorner else FullCorner
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        contentPadding = PaddingValues(horizontal = if (narrow) 4.dp else 20.dp, vertical = 4.dp),
        modifier = modifier.widthIn(max = CallButtonMaxWidth).fillMaxWidth().outerFocusRing(corner)
            .heightIn(min = if (oneLine) BottomBarButtonHeight else CallButtonHeight)
    ) {
        if (!narrow) {
            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        }
        if (oneLine) {
            Text(text = fullLabel, style = typography.labelLarge)
            Spacer(Modifier.width(10.dp))
            Text(text = tel, style = number)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (narrow) stringResource(Res.string.action_call) else fullLabel,
                    style = typography.labelLarge
                )
                // 번호는 중간에서 끊지 않는다
                Text(text = tel, style = number, maxLines = 1, softWrap = false)
            }
        }
    }
}

private val CallButtonHeight = 60.dp
private val CallButtonNarrowCorner = 20.dp
private val CallButtonMaxWidth = 480.dp

@Composable
private fun NoTelNotice(narrow: Boolean, onOpenShelter: (() -> Unit)?, modifier: Modifier) {
    val notice: @Composable (Modifier) -> Unit = {
        WordText(
            text = stringResource(Res.string.shelter_no_tel),
            style = MaterialTheme.typography.bodyMedium,
            modifier = it
        )
    }
    val button: @Composable () -> Unit = {
        if (onOpenShelter != null) {
            SoftButton(stringResource(Res.string.action_shelter_info), onOpenShelter)
        }
    }
    if (narrow) {
        Column(modifier) {
            notice(Modifier)
            button()
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier
        ) {
            notice(Modifier.weight(1f))
            button()
        }
    }
}

/** 공유 링크로 바로 들어왔을 때 뒤로 화살표 대신 두는 로고와 이름 — 누르면 목록. 제목이 나오면 이름은 비킨다. */
@Composable
private fun HomeButton(showName: Boolean, onClick: () -> Unit) {
    val name = stringResource(Res.string.app_name)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .innerFocusRing()
            .clip(CircleShape)
            .clickable(
                onClickLabel = stringResource(Res.string.action_go_to_list),
                role = Role.Button,
                onClick = onClick
            )
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp)
            .clearAndSetSemantics {
                contentDescription = name
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
    ) {
        // 원본(375px)을 28dp로 크게 줄인다 — 기본 품질로는 선이 계단처럼 깨진다
        val logo = imageResource(Res.drawable.logo_white)
        Icon(
            painter = remember(logo) { BitmapPainter(logo, filterQuality = FilterQuality.Medium) },
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        if (showName) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/**
 * 본문(B4): 칸이 받은 폭 < 600dp → 1단, ≥ 600dp → 2단(왼쪽 40%·280~420dp에 사진 + 이름·상태,
 * 오른쪽에 나머지). 순서: 사진 → 이름·상태 → 담당 보호소 → 요약 → 특징·접수·건강·공고·안내·출처. 전체가 한 `verticalScroll`, 본문 최대 840dp 가운데.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailContent(
    state: AnimalDetailUiState,
    detail: AnimalDetailUi,
    nameLine: NameLineTracker,
    barState: TopAppBarState,
    onOpenPhoto: (Int) -> Unit,
    onOpenShelter: () -> Unit,
    onDial: (String) -> Unit,
    onOpenMap: (MapTarget) -> Unit,
    onCopyAddress: (String) -> Unit,
    onOpenContact: () -> Unit,
    fromLink: Boolean,
) {
    val photoTitle = detail.titleParts.map { it.resolve() }.joinToString(PART_SEPARATOR)
    // 사진 쪽 상태는 단 갈래(1단·2단) 위에서 한 번 — 갈래마다 만들면 칸 폭이 600dp를 넘나들 때 첫 사진으로 돌아간다(5a K1)
    val pagerState = rememberPanePagerState { detail.photoUrls.size }
    var traitsCut by remember(detail.desertionNo) { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val paneWidth = maxWidth
        val twoColumn = paneWidth >= TwoColumnMinWidth
        // 폰 가로: 사진 옆에 이름과 상태를 둔다 — 아래에 두면 첫 화면에서 안 보인다
        val headerBeside = twoColumn && isHeightCompact()
        // 낮은 창에서도 이름과 상태가 첫 화면에 남게 사진 높이를 줄인다
        val photoMaxHeight: Dp =
            if (headerBeside) {
                (maxHeight - PagerReserve - if (fromLink) EntryLineReserve else 0.dp)
                    .coerceAtLeast(PhotoMinHeightBeside)
            } else {
                (maxHeight - HeaderReserve).coerceAtLeast(PhotoMinHeight)
            }
        // 컴포지션 중에 바깥 상태를 쓰지 않는다 — 적용된 뒤에 바 제목 규칙에 알린다(R9).
        SideEffect { nameLine.twoColumn = twoColumn }
        val edge = if (twoColumn) 24.dp else 16.dp
        val photo: @Composable () -> Unit = {
            PhotoPager(
                urls = detail.photoUrls,
                title = photoTitle,
                maxSide = PhotoMaxSide,
                pagerState = pagerState,
                onOpen = onOpenPhoto,
                maxPhotoHeight = photoMaxHeight,
                showDrawing = !detail.endedByDeath
            )
        }
        val nameLineModifier = Modifier.onGloballyPositioned {
            nameLine.lineBottom = it.positionInRoot().y + it.size.height
        }
        val header: @Composable () -> Unit = {
            DetailHeader(
                detail = detail,
                onTraitsCut = { traitsCut = it },
                nameLineModifier = nameLineModifier
            )
        }
        val sections: @Composable () -> Unit = {
            ShelterSection(
                detail = detail,
                today = state.shelterToday,
                dataNotice = state.shelterNotice,
                hasMap = state.map != null,
                onDial = onDial,
                onCopyAddress = onCopyAddress,
                onOpenMap = { state.map?.let(onOpenMap) },
                onOpenShelter = onOpenShelter
            )
            SummaryGrid(detail)
            DetailSectionsBody(
                detail = detail,
                showTraits = traitsCut || detail.hasMoreTraits,
                onOpenContact = onOpenContact
            )
        }
        val banner: @Composable () -> Unit = {
            if (fromLink) {
                WordText(
                    text = stringResource(Res.string.link_entry_about),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (state.isStale) {
                NoticeBanner(stringResource(Res.string.detail_notice_gone))
            } else if (state.isRefreshFailed) {
                NoticeBanner(stringResource(Res.string.detail_notice_not_refreshed))
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
                .onGloballyPositioned { nameLine.viewportTop = it.positionInRoot().y }
                .verticalScroll(rememberTopScrollState(barState))
                .testTag(TestTags.DETAIL_SCROLL)
        ) {
            if (twoColumn) {
                val contentWidth = min(paneWidth, ContentMaxWidth) - edge * 2
                val leftWidth = (contentWidth * LEFT_COLUMN_FRACTION)
                    .coerceIn(LeftColumnMin, LeftColumnMax)
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()
                        .padding(horizontal = edge, vertical = 16.dp)
                ) {
                    banner()
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.width(leftWidth)
                        ) {
                            photo()
                            if (!headerBeside) header()
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(SectionGap),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (headerBeside) header()
                            sections()
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = edge, end = edge, top = 4.dp, bottom = 24.dp)
                ) {
                    banner()
                    photo()
                    header()
                    Column(
                        verticalArrangement = Arrangement.spacedBy(SectionGap),
                        modifier = Modifier.padding(top = 12.dp)
                    ) { sections() }
                }
            }
        }
    }
}

/** 섹션 사이. */
private val SectionGap = 28.dp

@Composable
private fun PreviewDetail(
    state: AnimalDetailUiState,
    modifier: Modifier = Modifier,
    showBack: Boolean = true,
    fromLink: Boolean = false,
) {
    AnimalShelterTheme {
        AnimalDetailScreen(
            state = state,
            showBack = showBack,
            onBack = {},
            onToggleBookmark = {},
            onRetry = {},
            onGoToList = {},
            onOpenPhoto = {},
            onOpenShelter = {},
            onDial = {},
            onOpenMap = {},
            onCopyAddress = {},
            onMessageShown = {},
            onMessageAction = { _, _ -> },
            fromLink = fromLink,
            modifier = modifier
        )
    }
}

@Preview
@Composable
private fun DetailOneColumnRichPreview() {
    PreviewDetail(PreviewData.detailState(PreviewData.richAnimal, bookmarked = true))
}

@Preview
@Composable
private fun DetailOneColumnSparsePreview() {
    PreviewDetail(PreviewData.detailState(PreviewData.sparseAnimal))
}

@Preview
@Composable
private fun DetailTwoColumnPreview() {
    PreviewDetail(
        PreviewData.detailState(PreviewData.richAnimal),
        modifier = Modifier.width(760.dp),
        showBack = false
    )
}

@Preview
@Composable
private fun DetailTwoColumnSparsePreview() {
    PreviewDetail(
        PreviewData.detailState(PreviewData.sparseAnimal),
        modifier = Modifier.width(760.dp)
    )
}

@Preview
@Composable
private fun DetailNoTelFromLinkPreview() {
    val animal = PreviewData.richAnimal
    PreviewDetail(
        PreviewData.detailState(animal.copy(shelter = animal.shelter.copy(tel = null))),
        fromLink = true
    )
}

@Preview
@Composable
private fun DetailStalePreview() {
    PreviewDetail(
        PreviewData.detailState(PreviewData.richAnimal, bookmarked = true).copy(isStale = true)
    )
}

@Preview
@Composable
private fun DetailNotFoundPreview() {
    PreviewDetail(AnimalDetailUiState(notFound = true))
}

@Preview
@Composable
private fun DetailHiddenPreview() {
    PreviewDetail(AnimalDetailUiState(isHidden = true))
}

@Preview
@Composable
private fun DetailErrorPreview() {
    PreviewDetail(AnimalDetailUiState(error = uiText(Res.string.error_network), canRetry = true))
}
