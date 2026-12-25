package com.cherryzp.animalshelter.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.about_data_source
import com.cherryzp.animalshelter.resources.action_call
import com.cherryzp.animalshelter.resources.action_open_map
import com.cherryzp.animalshelter.resources.action_shelter_info
import com.cherryzp.animalshelter.resources.detail_report
import com.cherryzp.animalshelter.resources.disclaimer
import com.cherryzp.animalshelter.resources.ic_map
import com.cherryzp.animalshelter.resources.label_shelter_address
import com.cherryzp.animalshelter.resources.label_shelter_tel
import com.cherryzp.animalshelter.resources.promo_condition
import com.cherryzp.animalshelter.resources.promo_image_a11y
import com.cherryzp.animalshelter.resources.section_found
import com.cherryzp.animalshelter.resources.section_health
import com.cherryzp.animalshelter.resources.section_notice
import com.cherryzp.animalshelter.resources.section_promotions
import com.cherryzp.animalshelter.resources.section_shelter
import com.cherryzp.animalshelter.resources.section_source
import com.cherryzp.animalshelter.resources.section_traits
import com.cherryzp.animalshelter.resources.traits_source
import com.cherryzp.animalshelter.ui.common.PART_SEPARATOR
import com.cherryzp.animalshelter.ui.common.RowFocusCorner
import com.cherryzp.animalshelter.ui.common.StatusBadge
import com.cherryzp.animalshelter.ui.common.TestTags
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.WordText
import com.cherryzp.animalshelter.ui.common.copyOnLongPress
import com.cherryzp.animalshelter.ui.common.innerFocusRing
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.common.rememberImageModel
import com.cherryzp.animalshelter.ui.common.resolve
import com.cherryzp.animalshelter.ui.common.statusMessage
import com.cherryzp.animalshelter.ui.theme.TABULAR_NUMBERS
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// 상세 섹션(03 2.3, 06 4.2). 라벨(labelMedium·onSurfaceVariant) 위에 값(bodyLarge) — 표를 쓰지 않는다.

/** 섹션 제목(titleLarge + heading) 아래 내용. */
@Composable
fun DetailSection(title: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
        }
        content()
    }
}

/** 라벨 위에 값. */
@Composable
fun DetailRowView(row: DetailRow, modifier: Modifier = Modifier) {
    LabeledValue(
        label = row.label.resolve(),
        modifier = modifier
    ) {
        WordText(
            text = row.values.map { it.resolve() }.joinToString(PART_SEPARATOR),
            style = MaterialTheme.typography.bodyLarge.let {
                if (row.numeric) it.copy(fontFeatureSettings = TABULAR_NUMBERS) else it
            }
        )
    }
}

/** 라벨 위에 내용(값 하나 또는 칩 등). */
@Composable
fun LabeledValue(label: String, modifier: Modifier = Modifier, value: @Composable () -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        value()
    }
}

/** 행 목록(세로). */
@Composable
private fun DetailRows(rows: List<DetailRow>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { DetailRowView(it) }
    }
}

/**
 * 이름 묶음: 품종명 + 상태 배지, 보호소가 적은 특징 첫 줄, 상태 안내. 상세를 열자마자 "누구이고 지금 어떤가"가 보이게
 * 사진 바로 다음에 둔다.
 * @param onTraitsCut 특징이 두 줄에 다 들어가지 않아 줄였는지 — 줄였으면 아래에 전문을 둔다
 * @param nameLineModifier 품종명 줄에 붙인다 — 상세 바 제목이 이 줄의 위치를 잰다(3d D6)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailHeader(
    detail: AnimalDetailUi,
    onTraitsCut: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    nameLineModifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
                modifier = nameLineModifier
            ) {
                detail.name?.let {
                    WordText(
                        text = it.resolve(),
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                StatusBadge(
                    status = detail.status,
                    textStyle = MaterialTheme.typography.labelMedium,
                    onPage = true
                )
            }
            detail.traitsLead?.let {
                Column {
                    WordText(
                        text = it,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        onTextLayout = { result -> onTraitsCut(result.hasVisualOverflow) }
                    )
                    Text(
                        text = stringResource(Res.string.traits_source),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        StatusBox(detail.statusMessage)
    }
}

/** 상태 안내 상자. 공고 기간이면 분홍, 나머지는 베이지. */
@Composable
private fun StatusBox(message: StatusMessage) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = StatusBoxShape,
        color = if (message.isNoticing) colors.tertiaryContainer else colors.surfaceContainer,
        contentColor = if (message.isNoticing) colors.onTertiaryContainer else colors.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            WordText(
                text = message.title.resolve(),
                style = MaterialTheme.typography.titleMedium
            )
            if (message.body.isNotEmpty()) {
                WordText(
                    text = message.body.map { it.resolve() }.joinToString(" "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private val StatusBoxShape = RoundedCornerShape(24.dp)

/** 성별 | 중성화, 나이 | 체중, 색상 | 축종 — 두 칸 격자(3e E1). 값이 없는 칸은 빠지고 뒤가 당겨진다. */
@Composable
fun SummaryGrid(detail: AnimalDetailUi, modifier: Modifier = Modifier) {
    if (detail.summary.isEmpty()) return
    // 칸 폭과 무관하게 한 줄에 둘, 같은 폭(R1) — 둘째 열이 줄마다 같은 자리. 마지막 홀수 항목은 줄 전체.
    FlowRow(
        maxItemsInEachRow = 2,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        detail.summary.forEachIndexed { index, row ->
            DetailRowView(row, Modifier.weight(1f).testTag(TestTags.summaryItem(index)))
        }
    }
}

/** 담당 보호소. 이름 묶음 바로 다음. */
@Composable
fun ShelterSection(
    detail: AnimalDetailUi,
    today: List<UiText>,
    dataNotice: UiText?,
    hasMap: Boolean,
    onDial: (String) -> Unit,
    onCopyAddress: (String) -> Unit,
    onOpenMap: () -> Unit,
    onOpenShelter: () -> Unit,
) {
    val shelter = detail.shelter ?: return
    DetailSection(stringResource(Res.string.section_shelter)) {
        ShelterSummary(
            shelter = shelter,
            today = today,
            dataNotice = dataNotice,
            hasMap = hasMap,
            onDial = onDial,
            onCopyAddress = onCopyAddress,
            onOpenMap = onOpenMap,
            onOpenShelter = onOpenShelter
        )
    }
}

/** 요약 아래의 나머지: 특징 전문 → 접수 → 건강 → 공고 → 보호소 안내 → 출처. 빈 섹션은 숨긴다. */
@Composable
fun DetailSectionsBody(detail: AnimalDetailUi, showTraits: Boolean, onOpenContact: () -> Unit) {
    detail.traits?.takeIf { showTraits }?.let { traits ->
        DetailSection(stringResource(Res.string.section_traits)) {
            WordText(text = traits, style = MaterialTheme.typography.bodyLarge)
        }
    }
    if (detail.found.isNotEmpty()) {
        DetailSection(stringResource(Res.string.section_found)) { DetailRows(detail.found) }
    }
    if (detail.health.isNotEmpty()) {
        DetailSection(stringResource(Res.string.section_health)) { DetailRows(detail.health) }
    }
    if (detail.notice.isNotEmpty()) {
        DetailSection(stringResource(Res.string.section_notice)) { DetailRows(detail.notice) }
    }
    if (detail.promotions.isNotEmpty()) {
        DetailSection(stringResource(Res.string.section_promotions)) {
            detail.promotions.forEach { PromotionCard(it) }
        }
    }
    DetailSection(stringResource(Res.string.section_source)) {
        SourceText()
        SoftButton(text = stringResource(Res.string.detail_report), onClick = onOpenContact)
    }
}

/** 출처·면책(상세·보호소·설정 공용). */
@Composable
fun SourceText(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WordText(
            text = stringResource(Res.string.about_data_source),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        WordText(
            text = stringResource(Res.string.disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 이름, 오늘 운영시간(B7), 주소(길게 눌러 복사), 전화(탭 → 다이얼, 목록 값), 버튼 지도(좌표 있을 때)·보호소 정보(등록번호
 * 있을 때).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShelterSummary(
    shelter: DetailShelterUi,
    today: List<UiText>,
    dataNotice: UiText?,
    hasMap: Boolean,
    onDial: (String) -> Unit,
    onCopyAddress: (String) -> Unit,
    onOpenMap: () -> Unit,
    onOpenShelter: () -> Unit,
) {
    val typography = MaterialTheme.typography
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            shelter.name?.let { WordText(text = it, style = typography.titleMedium) }
            if (today.isNotEmpty()) {
                WordText(
                    text = today.map { it.resolve() }.joinToString(PART_SEPARATOR),
                    style = typography.bodyMedium.copy(fontFeatureSettings = TABULAR_NUMBERS)
                )
            }
            dataNotice?.let {
                WordText(text = it.resolve(), style = typography.bodySmall, color = muted)
            }
        }
        shelter.address?.let { address ->
            LabeledValue(
                label = stringResource(Res.string.label_shelter_address),
                modifier = Modifier.copyOnLongPress { onCopyAddress(address) }
            ) {
                WordText(text = address, style = typography.bodyLarge)
            }
        }
        shelter.tel?.let { tel ->
            val callLabel = stringResource(Res.string.action_call)
            LabeledValue(
                label = stringResource(Res.string.label_shelter_tel),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .innerFocusRing(RowFocusCorner)
                    .clickable(onClickLabel = callLabel) { onDial(tel) }
            ) {
                Text(
                    text = tel,
                    style = typography.bodyLarge.copy(
                        fontFeatureSettings = TABULAR_NUMBERS,
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
        if (hasMap || shelter.regNo != null) {
            // 줄을 넘기면(큰 글자) 버튼끼리 붙지 않게 세로도 8dp(3d 점검 A7)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasMap) {
                    SoftButton(
                        text = stringResource(Res.string.action_open_map),
                        onClick = onOpenMap,
                        icon = painterResource(Res.drawable.ic_map)
                    )
                }
                if (shelter.regNo != null) {
                    SoftButton(
                        text = stringResource(Res.string.action_shelter_info),
                        onClick = onOpenShelter,
                        icon = rememberVectorPainter(Icons.Outlined.Info)
                    )
                }
            }
        }
    }
}

/** 베이지 알약 버튼 — 노란 버튼은 화면에서 전화 하나뿐이라 나머지 행동은 이것으로 둔다. */
@Composable
fun SoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier.outerFocusRing().heightIn(min = 48.dp)
    ) {
        icon?.let {
            Icon(it, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelMedium)
    }
}

/** 보호소 안내 카드 하나. */
@Composable
private fun PromotionCard(promo: PromotionUi) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            val typeText = promo.type.resolve()
            // 종류 라벨은 행동이 아니다 → onSurfaceVariant(R2 — primary 글자는 전화번호 링크에만)
            Text(
                text = typeText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            promo.title?.let { Text(text = it, style = MaterialTheme.typography.titleSmall) }
            promo.period?.let {
                Text(
                    text = it.resolve(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = TABULAR_NUMBERS
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            promo.condition?.let {
                LabeledValue(label = stringResource(Res.string.promo_condition)) {
                    Text(text = it, style = MaterialTheme.typography.bodyMedium)
                }
            }
            promo.text?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
            promo.imageUrl?.let {
                AsyncImage(
                    model = rememberImageModel(it),
                    // 안내 제목, 없으면 종류 문구(R5)
                    contentDescription = stringResource(
                        Res.string.promo_image_a11y,
                        promo.title ?: typeText
                    ),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp)
                )
            }
        }
    }
}

/** 상단 배너(재조회 0건 등): 아이콘 + 한 문장, `secondaryContainer`. */
@Composable
fun NoticeBanner(text: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.statusMessage()
            )
        }
    }
}
