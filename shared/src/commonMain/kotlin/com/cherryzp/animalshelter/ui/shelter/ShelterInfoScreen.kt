package com.cherryzp.animalshelter.ui.shelter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cherryzp.animalshelter.platform.ExternalActions
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.action_back
import com.cherryzp.animalshelter.resources.action_call
import com.cherryzp.animalshelter.resources.action_official_site
import com.cherryzp.animalshelter.resources.action_open_map
import com.cherryzp.animalshelter.resources.action_retry
import com.cherryzp.animalshelter.resources.action_shelter_notices
import com.cherryzp.animalshelter.resources.disclaimer
import com.cherryzp.animalshelter.resources.error_network
import com.cherryzp.animalshelter.resources.label_data_date
import com.cherryzp.animalshelter.resources.label_designated_on
import com.cherryzp.animalshelter.resources.label_jibun_address
import com.cherryzp.animalshelter.resources.label_road_address
import com.cherryzp.animalshelter.resources.label_shelter_tel
import com.cherryzp.animalshelter.resources.label_shelter_tel_other
import com.cherryzp.animalshelter.resources.label_target_animals
import com.cherryzp.animalshelter.resources.section_facilities
import com.cherryzp.animalshelter.resources.shelter_limited_info
import com.cherryzp.animalshelter.resources.title_shelter
import com.cherryzp.animalshelter.ui.common.CenteredLoading
import com.cherryzp.animalshelter.ui.common.MessageSnackbarEffect
import com.cherryzp.animalshelter.ui.common.OFFICIAL_SITE_URL
import com.cherryzp.animalshelter.ui.common.PART_SEPARATOR
import com.cherryzp.animalshelter.ui.common.RowFocusCorner
import com.cherryzp.animalshelter.ui.common.WordText
import com.cherryzp.animalshelter.ui.common.copyOnLongPress
import com.cherryzp.animalshelter.ui.common.innerFocusRing
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.common.rememberTopScrollState
import com.cherryzp.animalshelter.ui.common.resolve
import com.cherryzp.animalshelter.ui.common.uiText
import com.cherryzp.animalshelter.ui.detail.DetailRowView
import com.cherryzp.animalshelter.ui.detail.LabeledValue
import com.cherryzp.animalshelter.ui.detail.MapTarget
import com.cherryzp.animalshelter.ui.detail.NoticeBanner
import com.cherryzp.animalshelter.ui.preview.PreviewData
import com.cherryzp.animalshelter.ui.theme.AnimalShelterTheme
import com.cherryzp.animalshelter.ui.theme.TABULAR_NUMBERS
import org.jetbrains.compose.resources.stringResource

/** 본문 최대 폭(세 번째 칸 360dp에서도, 한 칸 넓은 창에서도 읽기 좋게). */
private val ContentMaxWidth = 720.dp

/** 숫자 값(전화·시간·날짜·시설 수)은 고정폭 숫자(P7). */
@Composable
private fun numberStyle() =
    MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = TABULAR_NUMBERS)

/** 보호소 정보(ViewModel을 받아 상태를 모은다, P2). 전화·지도·복사는 여기서 부르고 결과만 알린다(B3). */
@Composable
fun ShelterInfoScreen(
    viewModel: ShelterInfoViewModel,
    onBack: () -> Unit,
    onShowNotices: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ShelterInfoScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onShowNotices = {
            viewModel.onShowNotices()
            onShowNotices()
        },
        onDial = { viewModel.onExternalActionResult(ExternalActions.dial(it)) },
        onOpenMap = {
            viewModel.onExternalActionResult(ExternalActions.openMap(it.lat, it.lng, it.label))
        },
        onCopyAddress = { ExternalActions.copyText(it, viewModel::onCopyResult) },
        onMessageShown = viewModel::onMessageShown,
        onOpenOfficialSite = {
            viewModel.onExternalActionResult(ExternalActions.openUrl(OFFICIAL_SITE_URL))
        },
        modifier = modifier
    )
}

/**
 * 보호소 정보(상태만, 03 2.6·브리핑 B12): 머리 / 연락·위치 / 시간 / 구조 대상 / 시설(접힘) / 이 보호소의 공고 /
 * 기준일 / 면책. 정보가 없으면(줄인 화면) 키의 이름·전화·주소만.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShelterInfoScreen(
    state: ShelterInfoUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onShowNotices: () -> Unit,
    onDial: (String) -> Unit,
    onOpenMap: (MapTarget) -> Unit,
    onCopyAddress: (String) -> Unit,
    onMessageShown: (id: Long) -> Unit,
    modifier: Modifier = Modifier,
    onOpenOfficialSite: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    MessageSnackbarEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = onMessageShown,
        onAction = { _, id -> onMessageShown(id) }
    )
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.title ?: stringResource(Res.string.title_shelter),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.innerFocusRing()) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.action_back)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (state.isLoading) {
            CenteredLoading(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberTopScrollState(scrollBehavior.state))
        ) {
            ShelterBody(
                state = state,
                onRetry = onRetry,
                onOpenOfficialSite = onOpenOfficialSite,
                onShowNotices = onShowNotices,
                onDial = onDial,
                onOpenMap = onOpenMap,
                onCopyAddress = onCopyAddress,
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun ShelterBody(
    state: ShelterInfoUiState,
    onRetry: () -> Unit,
    onOpenOfficialSite: () -> Unit,
    onShowNotices: () -> Unit,
    onDial: (String) -> Unit,
    onOpenMap: (MapTarget) -> Unit,
    onCopyAddress: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val info = state.info
    val tel = info?.tel ?: state.fallback.tel
    val roadAddress = info?.roadAddress ?: state.fallback.address
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        if (state.isLimited) NoticeBanner(stringResource(Res.string.shelter_limited_info))
        state.error?.let { error ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoticeBanner(error.resolve())
                OutlinedButton(
                    onClick = if (state.canRetry) onRetry else onOpenOfficialSite,
                    modifier = Modifier.outerFocusRing()
                ) {
                    Text(
                        stringResource(
                            if (state.canRetry) {
                                Res.string.action_retry
                            } else {
                                Res.string.action_official_site
                            }
                        )
                    )
                }
            }
        }
        if (info != null && info.header.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                info.header.forEach { DetailRowView(it) }
            }
        }
        ContactSection(
            tel = tel,
            otherTel = info?.otherTel,
            roadAddress = roadAddress,
            jibunAddress = info?.jibunAddress,
            map = info?.map,
            onDial = onDial,
            onOpenMap = onOpenMap,
            onCopyAddress = onCopyAddress
        )
        if (info != null && (state.today.isNotEmpty() || info.hours.isNotEmpty())) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.today.isNotEmpty()) {
                    WordText(
                        text = state.today.map { it.resolve() }.joinToString(PART_SEPARATOR),
                        style = MaterialTheme.typography.titleMedium
                            .copy(fontFeatureSettings = TABULAR_NUMBERS),
                        modifier = Modifier.semantics { heading() }
                    )
                }
                state.dataNotice?.let {
                    WordText(
                        text = it.resolve(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                info.hours.forEach { DetailRowView(it) }
            }
        }
        info?.targetAnimals?.let {
            LabeledValue(label = stringResource(Res.string.label_target_animals)) {
                WordText(text = it, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (info != null && info.facilities.isNotEmpty()) FacilitiesSection(info.facilities)
        // 전화(FilledTonal)보다 약하게 — 이 화면에서 가장 강한 행동은 전화다(R3)
        OutlinedButton(
            onClick = onShowNotices,
            modifier = Modifier.outerFocusRing().fillMaxWidth()
        ) {
            Text(stringResource(Res.string.action_shelter_notices))
        }
        if (info != null) DatesSection(info)
        WordText(
            text = stringResource(Res.string.disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 연락·위치: 전화(탭 → 다이얼), 도로명 주소(길게 눌러 복사), 지번(있을 때), 버튼 전화하기·지도에서 보기. */
@Composable
private fun ContactSection(
    tel: String?,
    otherTel: String?,
    roadAddress: String?,
    jibunAddress: String?,
    map: MapTarget?,
    onDial: (String) -> Unit,
    onOpenMap: (MapTarget) -> Unit,
    onCopyAddress: (String) -> Unit,
) {
    if (tel == null && roadAddress == null && jibunAddress == null && map == null) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val numbers = listOfNotNull(
            tel?.let { Res.string.label_shelter_tel to it },
            otherTel?.let { Res.string.label_shelter_tel_other to it }
        )
        numbers.forEach { (label, it) ->
            val callLabel = stringResource(Res.string.action_call)
            LabeledValue(
                label = stringResource(label),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .innerFocusRing(RowFocusCorner)
                    .clickable(onClickLabel = callLabel) { onDial(it) }
            ) {
                Text(
                    text = it,
                    style = numberStyle(),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        roadAddress?.let {
            LabeledValue(
                label = stringResource(Res.string.label_road_address),
                modifier = Modifier.copyOnLongPress { onCopyAddress(it) }
            ) {
                WordText(text = it, style = MaterialTheme.typography.bodyLarge)
            }
        }
        jibunAddress?.let {
            LabeledValue(
                label = stringResource(Res.string.label_jibun_address),
                modifier = Modifier.copyOnLongPress { onCopyAddress(it) }
            ) {
                WordText(text = it, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (tel != null || map != null) {
            // 줄을 넘기면(큰 글자) 버튼끼리 붙지 않게 세로도 8dp(3d 점검 A7)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tel?.let {
                    FilledTonalButton(onClick = {
                        onDial(it)
                    }, modifier = Modifier.outerFocusRing()) {
                        Text(stringResource(Res.string.action_call))
                    }
                }
                map?.let {
                    OutlinedButton(onClick = {
                        onOpenMap(it)
                    }, modifier = Modifier.outerFocusRing()) {
                        Text(stringResource(Res.string.action_open_map))
                    }
                }
            }
        }
    }
}

/** 시설(접힘, 값 있을 때만). 펼침 상태는 entry 안에서 저장된다. */
@Composable
private fun FacilitiesSection(lines: List<List<com.cherryzp.animalshelter.ui.common.UiText>>) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .innerFocusRing(RowFocusCorner)
                .clickable(role = Role.Button) { expanded = !expanded }
                .semantics {
                    // 펼침·접힘을 동작으로 알린다(스크린 리더가 상태를 읽는다)
                    if (expanded) {
                        collapse { true.also { expanded = false } }
                    } else {
                        expand { true.also { expanded = true } }
                    }
                }
        ) {
            Text(
                text = stringResource(Res.string.section_facilities),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null
            )
        }
        if (expanded) {
            lines.forEach { parts ->
                Text(
                    text = parts.map { it.resolve() }.joinToString(PART_SEPARATOR),
                    style = numberStyle()
                )
            }
        }
    }
}

/** 기준일: 지정일·데이터 기준일. 오래됐다는 안내는 운영시간 바로 아래에 있다. */
@Composable
private fun DatesSection(info: ShelterInfoUi) {
    if (info.designatedOn == null && info.dataDate == null) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        info.designatedOn?.let {
            LabeledValue(label = stringResource(Res.string.label_designated_on)) {
                Text(it, style = numberStyle())
            }
        }
        info.dataDate?.let { date ->
            LabeledValue(label = stringResource(Res.string.label_data_date)) {
                Text(date, style = numberStyle())
            }
        }
    }
}

@Composable
private fun PreviewShelter(state: ShelterInfoUiState) {
    AnimalShelterTheme {
        ShelterInfoScreen(
            state = state,
            onBack = {},
            onRetry = {},
            onShowNotices = {},
            onDial = {},
            onOpenMap = {},
            onCopyAddress = {},
            onMessageShown = {}
        )
    }
}

@Preview
@Composable
private fun ShelterFullPreview() {
    PreviewShelter(PreviewData.shelterState())
}

@Preview
@Composable
private fun ShelterLimitedPreview() {
    PreviewShelter(
        ShelterInfoUiState(
            title = "제2동물보호센터",
            fallback = PreviewData.shelterFallback,
            isLimited = true
        )
    )
}

@Preview
@Composable
private fun ShelterErrorPreview() {
    PreviewShelter(
        ShelterInfoUiState(
            title = "제2동물보호센터",
            fallback = PreviewData.shelterFallback,
            error = uiText(Res.string.error_network),
            canRetry = true
        )
    )
}
