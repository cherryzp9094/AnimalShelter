package com.cherryzp.animalshelter.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cherryzp.animalshelter.model.AnimalKind
import com.cherryzp.animalshelter.model.SortOrder
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.condition_change
import com.cherryzp.animalshelter.resources.condition_line
import com.cherryzp.animalshelter.resources.empty_change_filter
import com.cherryzp.animalshelter.resources.kind_cat
import com.cherryzp.animalshelter.resources.kind_dog
import com.cherryzp.animalshelter.resources.quick_kind_all
import com.cherryzp.animalshelter.resources.sort_button
import com.cherryzp.animalshelter.resources.sort_closing_soon
import com.cherryzp.animalshelter.resources.sort_latest
import com.cherryzp.animalshelter.resources.state_notice
import com.cherryzp.animalshelter.ui.common.ChoicePill
import com.cherryzp.animalshelter.ui.common.RowFocusCorner
import com.cherryzp.animalshelter.ui.common.TestTags
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.choiceState
import com.cherryzp.animalshelter.ui.common.innerFocusRing
import com.cherryzp.animalshelter.ui.common.keepWords
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.common.resolve
import com.cherryzp.animalshelter.ui.theme.DialogShape
import com.cherryzp.animalshelter.ui.theme.TABULAR_NUMBERS
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * 목록 머리(카드와 함께 스크롤): 빠른 조건 칩 → 지금 조건 한 줄(누르면 조건 화면) → 결과 수와 정렬.
 * 정렬을 결과 수 옆에 글자로 둬 무슨 순서인지 늘 보인다.
 */
@Composable
fun ListHeader(
    state: AnimalListUiState,
    onQuickKind: (AnimalKind?) -> Unit,
    onToggleNoticing: () -> Unit,
    onOpenFilter: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        QuickChips(state.quickFilter, onQuickKind, onToggleNoticing)
        if (state.condition.isNotEmpty()) ConditionRow(state.condition, onOpenFilter)
        CountAndSort(state.header, state.pendingSort ?: state.sort, onSortSelected)
    }
}

/** 모든 동물 · 개 · 고양이(하나만) + 공고중(켜고 끄기). 기타 축종을 골랐으면 셋 다 꺼진다(요약 줄이 알린다). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickChips(
    quick: QuickFilter,
    onKind: (AnimalKind?) -> Unit,
    onToggleNoticing: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().testTag(TestTags.QUICK_CHIPS)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.selectableGroup()
        ) {
            listOf(
                null to Res.string.quick_kind_all,
                AnimalKind.DOG to Res.string.kind_dog,
                AnimalKind.CAT to Res.string.kind_cat
            ).forEach { (kind, label) ->
                ChoicePill(
                    text = stringResource(label),
                    selected = quick.kind == kind,
                    onClick = { onKind(kind) },
                    modifier = Modifier.testTag(TestTags.quickKind(kind))
                )
            }
        }
        ChoicePill(
            text = stringResource(Res.string.state_notice),
            selected = quick.noticing,
            onClick = onToggleNoticing,
            role = Role.Checkbox,
            modifier = Modifier.testTag(TestTags.QUICK_NOTICING)
        )
    }
}

/** "조건: 전국, 최근 1개월 … 바꾸기" — 줄 전체가 누르는 자리다. */
@Composable
private fun ConditionRow(condition: List<UiText>, onOpenFilter: () -> Unit) {
    val parts = condition.map { it.resolve() }.joinToString(", ")
    val line = stringResource(Res.string.condition_line, parts)
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(top = 4.dp)
            .fillMaxWidth()
            .outerFocusRing(RowFocusCorner)
            .clickable(
                onClickLabel = stringResource(Res.string.empty_change_filter),
                role = Role.Button,
                onClick = onOpenFilter
            )
            .heightIn(min = 48.dp)
            .testTag(TestTags.CONDITION_ROW)
    ) {
        Text(
            text = line.keepWords(),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).semantics { text = AnnotatedString(line) }
        )
        Text(
            text = stringResource(Res.string.condition_change),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/** 결과 수(왼쪽)와 정렬(오른쪽). 큰 글자에서는 두 줄이 된다. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountAndSort(count: UiText?, sort: SortOrder, onSortSelected: (SortOrder) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = count?.resolve().orEmpty(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = TABULAR_NUMBERS
            ),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 12.dp)
        )
        SortButton(sort, onSortSelected)
    }
}

private val SortLabels: List<Pair<SortOrder, StringResource>> = listOf(
    SortOrder.LATEST to Res.string.sort_latest,
    SortOrder.CLOSING_SOON to Res.string.sort_closing_soon
)

/** "정렬: 최신순 ▾" → 메뉴. [checked]는 전환 중이면 목표 정렬. */
@Composable
private fun SortButton(checked: SortOrder, onSortSelected: (SortOrder) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { expanded = true },
            // 화살표 안쪽 여백만큼 오른쪽을 비워 위 줄의 "바꾸기"와 끝을 맞춘다
            contentPadding = PaddingValues(start = 12.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .innerFocusRing()
                .testTag(TestTags.SORT_BUTTON)
        ) {
            Text(
                text = stringResource(
                    Res.string.sort_button,
                    stringResource(SortLabels.first { it.first == checked }.second)
                ),
                style = MaterialTheme.typography.titleSmall
            )
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = DialogShape
        ) {
            SortLabels.forEach { (order, label) ->
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    onClick = {
                        expanded = false
                        onSortSelected(order)
                    },
                    // 체크 아이콘은 장식이라 지금 정렬을 스크린 리더에 상태로 알린다(3d 점검 A1)
                    modifier = Modifier
                        .innerFocusRing(RowFocusCorner)
                        .choiceState(order == checked)
                        .semantics { selected = order == checked },
                    trailingIcon = {
                        if (order == checked) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )
            }
        }
    }
}
