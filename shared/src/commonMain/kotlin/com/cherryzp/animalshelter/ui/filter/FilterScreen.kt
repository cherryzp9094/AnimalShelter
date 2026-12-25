package com.cherryzp.animalshelter.ui.filter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cherryzp.animalshelter.data.repository.CacheState
import com.cherryzp.animalshelter.data.repository.CodeTable
import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.Kind
import com.cherryzp.animalshelter.model.Neutered
import com.cherryzp.animalshelter.model.NoticeState
import com.cherryzp.animalshelter.model.SearchFilter
import com.cherryzp.animalshelter.model.Sex
import com.cherryzp.animalshelter.model.ShelterCode
import com.cherryzp.animalshelter.model.Sido
import com.cherryzp.animalshelter.model.Sigungu
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.action_back
import com.cherryzp.animalshelter.resources.choice_all
import com.cherryzp.animalshelter.resources.choice_no
import com.cherryzp.animalshelter.resources.choice_unknown
import com.cherryzp.animalshelter.resources.choice_yes
import com.cherryzp.animalshelter.resources.filter_apply
import com.cherryzp.animalshelter.resources.filter_breed
import com.cherryzp.animalshelter.resources.filter_breed_hint_select_kind
import com.cherryzp.animalshelter.resources.filter_breed_search
import com.cherryzp.animalshelter.resources.filter_date
import com.cherryzp.animalshelter.resources.filter_include_deaths
import com.cherryzp.animalshelter.resources.filter_include_deaths_disabled
import com.cherryzp.animalshelter.resources.filter_kind_breed
import com.cherryzp.animalshelter.resources.filter_less
import com.cherryzp.animalshelter.resources.filter_more
import com.cherryzp.animalshelter.resources.filter_neuter
import com.cherryzp.animalshelter.resources.filter_region
import com.cherryzp.animalshelter.resources.filter_region_shelter
import com.cherryzp.animalshelter.resources.filter_region_sido
import com.cherryzp.animalshelter.resources.filter_region_sigungu
import com.cherryzp.animalshelter.resources.filter_reset
import com.cherryzp.animalshelter.resources.filter_sex
import com.cherryzp.animalshelter.resources.filter_state
import com.cherryzp.animalshelter.resources.filter_state_closing_soon_hint
import com.cherryzp.animalshelter.resources.filter_state_hint
import com.cherryzp.animalshelter.resources.kind_all
import com.cherryzp.animalshelter.resources.kind_cat
import com.cherryzp.animalshelter.resources.kind_dog
import com.cherryzp.animalshelter.resources.kind_other
import com.cherryzp.animalshelter.resources.sex_female
import com.cherryzp.animalshelter.resources.sex_male
import com.cherryzp.animalshelter.resources.state_all
import com.cherryzp.animalshelter.resources.state_notice
import com.cherryzp.animalshelter.resources.state_protect
import com.cherryzp.animalshelter.resources.title_filter
import com.cherryzp.animalshelter.ui.common.BottomBar
import com.cherryzp.animalshelter.ui.common.BottomBarButtonHeight
import com.cherryzp.animalshelter.ui.common.ChoicePill
import com.cherryzp.animalshelter.ui.common.QuickDate
import com.cherryzp.animalshelter.ui.common.RowFocusCorner
import com.cherryzp.animalshelter.ui.common.TestTags
import com.cherryzp.animalshelter.ui.common.innerFocusRing
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.theme.AnimalShelterTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** 폼 본문 최대 폭(넓은 창에서 가운데). */
private val FormMaxWidth = 640.dp

private val ApplyMaxWidth = 480.dp

/**
 * 필터 화면(ViewModel을 받아 상태를 모은다). "검색하기"는 검색을 시작하고 바로 닫는다(브리핑 A17).
 * 전체 화면 push — 두 칸에서도 칸 메타데이터 없이(P11).
 */
@Composable
fun FilterScreen(viewModel: FilterViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FilterScreen(
        state = state,
        onBack = onBack,
        onKindSelected = viewModel::onKindSelected,
        onBreedQueryChanged = viewModel::onBreedQueryChanged,
        onBreedSelected = viewModel::onBreedSelected,
        onQuickDate = viewModel::onQuickDate,
        onDateFromPicked = viewModel::onDateFromPicked,
        onDateToPicked = viewModel::onDateToPicked,
        onSidoSelected = viewModel::onSidoSelected,
        onSigunguSelected = viewModel::onSigunguSelected,
        onShelterSelected = viewModel::onShelterSelected,
        onStateSelected = viewModel::onStateSelected,
        onIncludeEndedByDeathChanged = viewModel::onIncludeEndedByDeathChanged,
        onSexSelected = viewModel::onSexSelected,
        onNeuteredSelected = viewModel::onNeuteredSelected,
        onRetryCodes = viewModel::onRetryCodes,
        onReset = viewModel::onReset,
        onApply = {
            viewModel.onApply()
            onBack()
        },
        modifier = modifier
    )
}

/** 필터 화면(상태만 — `@Preview`·UI 테스트). 지역 → 축종과 품종 → 상태 → 접수일 → (접힘) 성별·중성화. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    state: FilterUiState,
    onBack: () -> Unit,
    onKindSelected: (AnimalKind?) -> Unit,
    onBreedQueryChanged: (String) -> Unit,
    onBreedSelected: (Kind?) -> Unit,
    onQuickDate: (QuickDate?) -> Unit,
    onDateFromPicked: (LocalDate) -> Unit,
    onDateToPicked: (LocalDate) -> Unit,
    onSidoSelected: (Sido?) -> Unit,
    onSigunguSelected: (Sigungu?) -> Unit,
    onShelterSelected: (ShelterCode?) -> Unit,
    onStateSelected: (NoticeState) -> Unit,
    onIncludeEndedByDeathChanged: (Boolean) -> Unit,
    onSexSelected: (Sex?) -> Unit,
    onNeuteredSelected: (Neutered?) -> Unit,
    onRetryCodes: (CodeTable) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filter = state.filter
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.title_filter),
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
                }
            )
        },
        bottomBar = {
            FilterBottomBar(canApply = state.canApply, onReset = onReset, onApply = onApply)
        }
    ) { innerPadding ->
        // 품종 검색 칸이 키보드에 가리지 않게: 바깥 inset을 소비한 뒤 imePadding → verticalScroll(C4, edge-to-edge 스킬)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(28.dp),
                modifier = Modifier.widthIn(max = FormMaxWidth).fillMaxWidth().padding(16.dp)
            ) {
                Section(Res.string.filter_region) {
                    val sidoField: @Composable (Modifier) -> Unit = {
                        CodeDropdown(
                            label = stringResource(Res.string.filter_region_sido),
                            state = state.sido,
                            selectedName = filter.sidoName,
                            itemName = { it.name },
                            onSelected = onSidoSelected,
                            onRetry = { onRetryCodes(CodeTable.Sido) },
                            modifier = it
                        )
                    }
                    val sigunguField: @Composable (Modifier) -> Unit = {
                        CodeDropdown(
                            label = stringResource(Res.string.filter_region_sigungu),
                            state = state.sigungu,
                            selectedName = filter.sigunguName,
                            itemName = { it.name },
                            onSelected = onSigunguSelected,
                            onRetry = {
                                filter.sidoCode?.let { onRetryCodes(CodeTable.Sigungu(it)) }
                            },
                            modifier = it
                        )
                    }
                    FieldPair(first = sidoField, second = sigunguField)
                    CodeDropdown(
                        label = stringResource(Res.string.filter_region_shelter),
                        state = state.shelters,
                        selectedName = filter.shelterName,
                        itemName = { it.name },
                        onSelected = onShelterSelected,
                        onRetry = {
                            val sido = filter.sidoCode
                            val sigungu = filter.sigunguCode
                            if (sido != null &&
                                sigungu != null
                            ) {
                                onRetryCodes(CodeTable.Shelters(sido, sigungu))
                            }
                        }
                    )
                }
                Section(Res.string.filter_kind_breed) {
                    ChoiceRow(
                        tag = "kind",
                        options = listOf(
                            null to Res.string.kind_all,
                            AnimalKind.DOG to Res.string.kind_dog,
                            AnimalKind.CAT to Res.string.kind_cat,
                            AnimalKind.OTHER to Res.string.kind_other
                        ),
                        selected = filter.kind,
                        onSelected = onKindSelected
                    )
                    val kind = filter.kind
                    CodeDropdown(
                        label = stringResource(Res.string.filter_breed),
                        state = state.kinds,
                        selectedName = filter.kindName,
                        itemName = { it.name },
                        onSelected = onBreedSelected,
                        onRetry = { kind?.let { onRetryCodes(CodeTable.Kinds(it)) } },
                        disabledHint = stringResource(Res.string.filter_breed_hint_select_kind),
                        query = state.breedQuery,
                        onQueryChange = onBreedQueryChanged,
                        placeholder = stringResource(Res.string.filter_breed_search)
                    )
                }
                Section(Res.string.filter_state) {
                    ChoiceRow(
                        tag = "state",
                        options = listOf(
                            NoticeState.ALL to Res.string.state_all,
                            NoticeState.NOTICE to Res.string.state_notice,
                            NoticeState.PROTECT to Res.string.state_protect
                        ),
                        selected = filter.state,
                        onSelected = onStateSelected
                    )
                    Hint(stringResource(Res.string.filter_state_hint))
                    if (state.showClosingSoonHint) {
                        Hint(
                            stringResource(Res.string.filter_state_closing_soon_hint)
                        )
                    }
                    // 5d: 상태가 전체일 때만 고를 수 있다 — 아니면 값은 그대로 두고 막는다
                    CheckRow(
                        label = stringResource(Res.string.filter_include_deaths),
                        checked = filter.includeEndedByDeath,
                        enabled = state.canIncludeEndedByDeath,
                        onCheckedChange = onIncludeEndedByDeathChanged
                    )
                    if (!state.canIncludeEndedByDeath) {
                        Hint(stringResource(Res.string.filter_include_deaths_disabled))
                    }
                }
                Section(Res.string.filter_date) {
                    DateRangeFields(
                        from = filter.dateFrom,
                        to = filter.dateTo,
                        today = state.today,
                        quickDate = state.quickDate,
                        error = state.dateError,
                        onQuickDate = onQuickDate,
                        onFromPicked = onDateFromPicked,
                        onToPicked = onDateToPicked
                    )
                }
                MoreSection(
                    chosen = listOfNotNull(
                        filter.sex?.let { stringResource(it.label()) },
                        filter.neutered?.let {
                            stringResource(Res.string.filter_neuter) + " " +
                                stringResource(it.label())
                        }
                    )
                ) {
                    Section(Res.string.filter_sex, MaterialTheme.typography.titleMedium) {
                        ChoiceRow(
                            tag = "sex",
                            options = listOf(
                                null to Res.string.choice_all,
                                Sex.MALE to Sex.MALE.label(),
                                Sex.FEMALE to Sex.FEMALE.label(),
                                Sex.UNKNOWN to Sex.UNKNOWN.label()
                            ),
                            selected = filter.sex,
                            onSelected = onSexSelected
                        )
                    }
                    Section(Res.string.filter_neuter, MaterialTheme.typography.titleMedium) {
                        ChoiceRow(
                            tag = "neuter",
                            options = listOf(
                                null to Res.string.choice_all,
                                Neutered.YES to Neutered.YES.label(),
                                Neutered.NO to Neutered.NO.label(),
                                Neutered.UNKNOWN to Neutered.UNKNOWN.label()
                            ),
                            selected = filter.neutered,
                            onSelected = onNeuteredSelected
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(
    title: StringResource,
    // 섹션 제목은 상세·보호소·설정과 같은 역할(3d 점검 A5). 접힌 구역 안의 제목만 한 단계 작게
    style: TextStyle = MaterialTheme.typography.titleLarge,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(title),
            style = style,
            modifier = Modifier.semantics { heading() }
        )
        content()
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * 체크 줄(5d — 설정의 `RadioRow`와 같은 방식): 줄 전체가 누르는 곳(48dp 이상, 역할 체크박스 — 노드 하나), 앞에
 * `Checkbox`(장식), 글 `bodyLarge`. 가로 여백은 섹션의 안내 글과 같다(줄 안 여백 없음).
 */
@Composable
private fun CheckRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .innerFocusRing(RowFocusCorner)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
    ) {
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)
            },
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
        )
    }
}

/** M3 비활성 글자의 불투명도. */
private const val DISABLED_CONTENT_ALPHA = 0.38f

/** 하나만 고르는 칩 묶음. 자리가 모자라면 다음 줄로 넘긴다. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChoiceRow(
    tag: String,
    options: List<Pair<T, StringResource>>,
    selected: T,
    onSelected: (T) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.selectableGroup()
    ) {
        options.forEach { (value, label) ->
            ChoicePill(
                text = stringResource(label),
                selected = value == selected,
                onClick = { onSelected(value) },
                modifier = Modifier.testTag(TestTags.choice(tag, value))
            )
        }
    }
}

private fun Sex.label(): StringResource = when (this) {
    Sex.MALE -> Res.string.sex_male
    Sex.FEMALE -> Res.string.sex_female
    Sex.UNKNOWN -> Res.string.choice_unknown
}

private fun Neutered.label(): StringResource = when (this) {
    Neutered.YES -> Res.string.choice_yes
    Neutered.NO -> Res.string.choice_no
    Neutered.UNKNOWN -> Res.string.choice_unknown
}

/**
 * 덜 쓰는 조건(성별·중성화)을 접어 둔다. 고른 값이 있으면 펼친 채로 열고, 접으면 고른 값([chosen])을 글로 남긴다 —
 * 걸려 있는 조건이 숨지 않게.
 */
@Composable
private fun MoreSection(chosen: List<String>, content: @Composable () -> Unit) {
    // null = 아직 누르지 않았다(값이 있는지로 정한다). 필터가 늦게 읽혀도 맞게 열린다
    var toggled by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val expanded = toggled ?: chosen.isNotEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .outerFocusRing(RowFocusCorner)
                .clickable(role = Role.Button) { toggled = !expanded }
                .testTag(TestTags.FILTER_MORE)
        ) {
            Column(Modifier.weight(1f, fill = false)) {
                Text(
                    stringResource(
                        if (expanded) Res.string.filter_less else Res.string.filter_more
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                if (!expanded && chosen.isNotEmpty()) Hint(chosen.joinToString(", "))
            }
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null
            )
        }
        if (expanded) {
            // 고르는 도중 "전체"로 되돌려도 저절로 접히지 않는다
            LaunchedEffect(Unit) { toggled = true }
            content()
        }
    }
}

/**
 * 하단 고정: 초기화(글자 버튼) + 검색하기(넓게, 날짜 오류가 있으면 비활성).
 * inset은 공용 [BottomBar](R6) — 가로 화면의 컷아웃을 피하고, 키보드가 열리면 바는 키보드 뒤에 있다.
 */
@Composable
private fun FilterBottomBar(canApply: Boolean, onReset: () -> Unit, onApply: () -> Unit) {
    BottomBar { narrow ->
        val padding = if (narrow) {
            PaddingValues(horizontal = 8.dp)
        } else {
            ButtonDefaults.ContentPadding
        }
        TextButton(
            onClick = onReset,
            contentPadding = padding,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.outerFocusRing().heightIn(min = BottomBarButtonHeight)
        ) {
            Text(stringResource(Res.string.filter_reset))
        }
        Button(
            onClick = onApply,
            contentPadding = padding,
            enabled = canApply,
            modifier = Modifier.outerFocusRing().weight(
                1f,
                fill = false
            ).widthIn(max = ApplyMaxWidth).fillMaxWidth()
                .heightIn(min = BottomBarButtonHeight)
                .testTag(TestTags.FILTER_APPLY)
        ) {
            Text(stringResource(Res.string.filter_apply))
        }
    }
}

@Preview
@Composable
private fun FilterScreenPreview() {
    AnimalShelterTheme {
        FilterScreen(
            state = FilterUiState(
                filter = SearchFilter(
                    kind = AnimalKind.DOG,
                    sidoCode = "6110000",
                    sidoName = "서울특별시"
                ),
                sido = CacheState(listOf(Sido("6110000", "서울특별시")), fresh = true, error = null),
                sigungu = CacheState(null, fresh = false, error = null),
                kinds = CacheState(listOf(Kind("000054", "골든 리트리버")), fresh = false, error = null),
                today = LocalDate(2026, 11, 4),
                showClosingSoonHint = true
            ),
            onBack = {},
            onKindSelected = {},
            onBreedQueryChanged = {},
            onBreedSelected = {},
            onQuickDate = {},
            onDateFromPicked = {},
            onDateToPicked = {},
            onSidoSelected = {},
            onSigunguSelected = {},
            onShelterSelected = {},
            onStateSelected = {},
            onIncludeEndedByDeathChanged = {},
            onSexSelected = {},
            onNeuteredSelected = {},
            onRetryCodes = {},
            onReset = {},
            onApply = {}
        )
    }
}
