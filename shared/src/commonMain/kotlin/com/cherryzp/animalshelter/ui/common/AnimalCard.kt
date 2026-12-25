package com.cherryzp.animalshelter.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.cherryzp.animalshelter.model.ListLayout
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.a11y_bookmarked
import com.cherryzp.animalshelter.resources.action_bookmark_add
import com.cherryzp.animalshelter.resources.action_bookmark_remove
import com.cherryzp.animalshelter.resources.ic_bookmark
import com.cherryzp.animalshelter.resources.ic_bookmark_border
import com.cherryzp.animalshelter.ui.theme.TABULAR_NUMBERS
import com.cherryzp.animalshelter.ui.theme.extendedColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 1열 카드 사진의 최대 높이(03 2.1). */
private val LargePhotoMaxHeight = 480.dp

/** 이 글자 배율부터 2열 카드의 1·2행(품종·성별 나이 체중)을 2줄까지(03 0.4, 중간 검토 F1). */
private const val TWO_LINE_FONT_SCALE = 1.3f

/**
 * 카드 하나가 두 형태를 그린다(03 2.1 표, 브리핑 A10, 중간 검토 F1). 글자는 두 형태 모두 1행 품종 / 2행 성별 · 나이 ·
 * 체중 / 3행 지역 · 접수 날짜. [ListLayout.LARGE] 1열(확대형)만 4행 색상 · 특징(2줄)과 5행 발견 장소를 더한다 — 2열은
 * 글자 폭이 136~160dp라 그 문장을 넣지 않는다(상세에서 본다). 카드 전체가 접근성 한 문장(P10), 북마크 버튼은 따로
 * 초점을 받는다.
 *
 * 카드에 바탕을 두지 않는다: 둥근 사진 아래 글이 화면 바탕에 바로 놓인다.
 *
 * @param selected 두 칸 이상에서 이 카드가 상세 칸에 열려 있다(3d D7) — 2dp `primary` 테두리 + `selected` 의미
 */
@Composable
fun AnimalCard(
    ui: AnimalCardUi,
    layout: ListLayout,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onPhotoResult: (loaded: Boolean) -> Unit = {},
) {
    val large = layout == ListLayout.LARGE
    val typography = MaterialTheme.typography
    val facts = ui.facts.map { it.resolve() }
    val received = ui.received?.resolve()
    val appearance = ui.appearance.map { it.resolve() }
    val savedInfo = ui.savedInfo?.resolve()
    val a11y = cardA11ySentence(
        title = ui.titleParts.map { it.resolve() },
        shelterLine = ui.shelterLine,
        status = ui.status.a11y.resolve(),
        bookmarked = if (ui.isBookmarked) stringResource(Res.string.a11y_bookmarked) else null,
        happenPlace = if (large) ui.happenPlace else null,
        received = received
    ).let { if (savedInfo != null) "$it, $savedInfo" else it }
    val twoLines = !large && LocalDensity.current.fontScale >= TWO_LINE_FONT_SCALE

    val photoCorner = if (large) LargePhotoCorner else PhotoCorner
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(photoCorner, photoCorner, TextCorner, TextCorner),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            // 선택 표시(안쪽 2dp primary, D7)와 같이 보일 수 있다
            .outerFocusRing(photoCorner, TextCorner)
            .testTag(TestTags.card(ui.desertionNo))
            .semantics(mergeDescendants = true) {
                contentDescription = a11y
                if (selected) this.selected = true
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val photoHeight = if (large) min(maxWidth, LargePhotoMaxHeight) else maxWidth
            AnimalImage(
                url = ui.photoUrl,
                frame = PhotoFrame.CARD,
                showDrawing = !ui.endedByDeath,
                onLoadResult = onPhotoResult,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(photoHeight)
                    .clip(RoundedCornerShape(photoCorner))
            )
            // 사진 없는 칸은 어두운 테마에서 배지 바탕과 색이 가깝다 — 가는 크림색 선으로 가른다
            val outline = MaterialTheme.extendedColors.noticing.container
            val onDarkCell = ui.photoUrl == null &&
                MaterialTheme.colorScheme.surface.luminance() < 0.5f
            StatusBadge(
                status = ui.status,
                textStyle = if (large) typography.labelMedium else typography.labelSmall,
                border = if (onDarkCell) BorderStroke(1.dp, outline) else null,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .clearAndSetSemantics {}
            )
            BookmarkButton(
                bookmarked = ui.isBookmarked,
                onClick = onBookmarkClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .testTag(TestTags.cardBookmark(ui.desertionNo))
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .padding(horizontal = if (large) 8.dp else 6.dp)
                .padding(top = 10.dp, bottom = 6.dp)
                .clearAndSetSemantics {}
        ) {
            ui.visibleRows(layout).forEach { row ->
                when (row) {
                    CardRow.BREED -> Text(
                        text = ui.breed.orEmpty(),
                        style = if (large) typography.headlineSmall else typography.titleMedium,
                        maxLines = if (twoLines) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    CardRow.FACTS -> Text(
                        text = facts.joinToString(PART_SEPARATOR).keepWords(),
                        style = (if (large) typography.bodyMedium else typography.bodySmall)
                            .copy(fontFeatureSettings = TABULAR_NUMBERS),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    CardRow.PLACE_DATE -> Text(
                        text = listOfNotNull(ui.region, received)
                            .joinToString(PART_SEPARATOR).keepWords(),
                        style = (if (large) typography.bodyMedium else typography.bodySmall)
                            .copy(fontFeatureSettings = TABULAR_NUMBERS),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    CardRow.APPEARANCE -> Text(
                        text = appearance.joinToString(PART_SEPARATOR).keepWords(),
                        style = typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    CardRow.SAVED_INFO -> Text(
                        text = savedInfo.orEmpty().keepWords(),
                        style = typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    CardRow.HAPPEN_PLACE -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = ui.happenPlace.orEmpty(),
                            style = typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * 사진 위 북마크 버튼: 터치 48dp, 아이콘 22dp, 지름 40dp 불투명 크림색 원.
 * 켜짐 `ic_bookmark`(채움), 꺼짐 `ic_bookmark_border`(선).
 * 누르면 scale 1 → 0.9 → 1(B8).
 */
@Composable
fun BookmarkButton(bookmarked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bounce = rememberPressBounce()
    // 사진 위라 배지처럼 두 테마가 같은 불투명 크림색
    val circle = MaterialTheme.extendedColors.noticing
    IconButton(
        onClick = {
            bounce.play()
            onClick()
        },
        modifier = modifier.innerFocusRing()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .bounce(bounce)
                .size(40.dp)
                .background(circle.container, CircleShape)
        ) {
            Icon(
                painter = painterResource(
                    if (bookmarked) Res.drawable.ic_bookmark else Res.drawable.ic_bookmark_border
                ),
                contentDescription = stringResource(
                    if (bookmarked) {
                        Res.string.action_bookmark_remove
                    } else {
                        Res.string.action_bookmark_add
                    }
                ),
                tint = circle.content,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/** 사진 모서리(2열·1열) — 초점 링의 위쪽도 여기에 맞춘다(M1). */
private val PhotoCorner = 36.dp
private val LargePhotoCorner = 44.dp

/** 글이 있는 카드 아래쪽 모서리. 크면 마지막 줄의 첫 글자가 잘린다. */
private val TextCorner = 12.dp
