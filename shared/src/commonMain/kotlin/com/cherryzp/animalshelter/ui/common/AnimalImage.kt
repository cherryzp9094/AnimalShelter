package com.cherryzp.animalshelter.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.decode.DataSource
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.a11y_photo_retry
import com.cherryzp.animalshelter.resources.ic_photo_failed
import com.cherryzp.animalshelter.resources.ic_photo_none
import com.cherryzp.animalshelter.resources.photo_failed
import com.cherryzp.animalshelter.resources.photo_none
import com.cherryzp.animalshelter.resources.photo_retry
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 세로 사진은 머리가 위쪽에 있어 위로 치우쳐 자른다(06 4.1). 중계 `sq480`의 gravity `y: 0.3`과 같다. */
private val PortraitAlignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.4f)

/** 위 겹(본 사진)의 단계(5c). */
private enum class PhotoStage { LOADING, FADING, DONE, FAILED }

/**
 * 동물 사진(브리핑 P6, 5c). 받는 중에는 바탕색만, 사진이 없으면 고양이 그림과 "사진이 없어요", 받지 못했으면 깨진 사진
 * 그림과 [다시 받기]를 보인다 — 공고에 사진이 없는 것과 연결이 안 되는 것은 사용자가 할 일이 다르다.
 * 크롭이면 세로 사진만 위쪽 치우침(`painter.intrinsicSize`로 판별). 사진 설명은 카드 문장·상세 `photo_a11y`가 맡는다.
 *
 * 사진 주소는 [LocalPhotoVariants]가 [frame]과 표시 폭(px)으로 바꾼다(웹 — 중계 `?size=`, Android는 그대로).
 * 자리표시 주소(웹 — 작은 사진 `_s`)가 있으면 **두 겹**이다(5c 1.5 (a)): 아래 겹 = 자리표시, 위 겹 = 본 사진, 같이 시작한다.
 * 위 겹은 crossfade(150ms)로 불투명한 아래 겹 위에 나타나고, 성공해 crossfade가 끝나면(메모리 캐시 적중·모션 줄이기면 바로)
 * 아래 겹을 뺀다 — `Fit`에서 비율 반올림으로 1px 테두리가 남지 않게. 위 겹이 실패하면 아래 겹도 빼고 실패 모습을 보인다.
 * 흐림 효과는 넣지 않는다(120px를 키운 것만으로 흐리고, 카드마다 blur 층은 웹 스크롤 비용이 든다).
 *
 * @param showDrawing 사진이 없을 때 그림을 넣을지. 사망으로 끝난 공고에는 넣지 않고 글만 보인다
 * @param onLoadResult 본 사진을 받았는지(true)·받지 못했는지(false) — 목록이 연달아 실패하는지 볼 때 쓴다
 */
@Composable
fun AnimalImage(
    url: String?,
    frame: PhotoFrame,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    background: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    showDrawing: Boolean = true,
    onLoadResult: (loaded: Boolean) -> Unit = {},
) {
    BoxWithConstraints(
        modifier = modifier.background(background),
        contentAlignment = Alignment.Center
    ) {
        if (url == null) {
            PhotoNone(showDrawing)
            return@BoxWithConstraints
        }
        val widthPx = if (constraints.hasBoundedWidth) constraints.maxWidth else 0
        val variants = LocalPhotoVariants.current
        val main = remember(variants, url, frame, widthPx) { variants.main(url, frame, widthPx) }
        val placeholder = remember(variants, url) { variants.placeholder(url) }
        val reducedMotion = LocalReducedMotion.current
        // [다시 받기]를 누를 때마다 1씩 — 사진 겹을 새로 만들어 요청을 다시 보낸다
        var attempt by remember(main) { mutableIntStateOf(0) }
        var stage by remember(main, attempt) { mutableStateOf(PhotoStage.LOADING) }
        if (stage == PhotoStage.FADING) {
            LaunchedEffect(main, attempt) {
                delay(PHOTO_CROSSFADE_MILLIS.toLong())
                stage = PhotoStage.DONE
            }
        }
        if (stage == PhotoStage.FAILED) {
            PhotoFailed(showIcon = maxWidth >= FailedIconMinWidth, onRetry = { attempt++ })
            return@BoxWithConstraints
        }
        if (placeholder != null && stage != PhotoStage.DONE) {
            PhotoLayer(url = placeholder, contentScale = contentScale)
        }
        key(attempt) {
            PhotoLayer(
                url = main,
                contentScale = contentScale,
                onSuccess = { success ->
                    stage =
                        if (reducedMotion || success.result.dataSource == DataSource.MEMORY_CACHE) {
                            PhotoStage.DONE
                        } else {
                            PhotoStage.FADING
                        }
                    onLoadResult(true)
                },
                onError = {
                    stage = PhotoStage.FAILED
                    onLoadResult(false)
                }
            )
        }
    }
}

/** 이보다 좁은 칸은 실패 그림을 빼고 글과 버튼만 — 배지·북마크와 겹치지 않게. */
private val FailedIconMinWidth = 160.dp

/** 공고에 사진이 없다: 고양이 선 그림 + "사진이 없어요". */
@Composable
private fun PhotoNone(showDrawing: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clearAndSetSemantics {}
    ) {
        if (showDrawing) {
            Icon(
                painter = painterResource(Res.drawable.ic_photo_none),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(60.dp)
            )
        }
        PhotoNote(stringResource(Res.string.photo_none))
    }
}

/** 사진을 받지 못했다: 깨진 사진 그림 + 글 + [다시 받기](카드 누름과 따로). */
@Composable
private fun PhotoFailed(showIcon: Boolean, onRetry: () -> Unit) {
    val retryName = stringResource(Res.string.a11y_photo_retry)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (showIcon) {
            Icon(
                painter = painterResource(Res.drawable.ic_photo_failed),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )
        }
        PhotoNote(
            stringResource(Res.string.photo_failed),
            Modifier.padding(top = 4.dp).clearAndSetSemantics {}
        )
        TextButton(
            onClick = onRetry,
            modifier = Modifier.innerFocusRing().semantics { contentDescription = retryName }
        ) {
            Text(
                stringResource(Res.string.photo_retry),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}

@Composable
private fun PhotoNote(text: String, modifier: Modifier = Modifier) = Text(
    text = text,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    modifier = modifier
)

/** 사진 한 겹: Coil `AsyncImage`, 세로 사진 치우침(크롭일 때), 모션 줄이기면 crossfade 끔. */
@Composable
private fun PhotoLayer(
    url: String,
    contentScale: ContentScale,
    onSuccess: (AsyncImagePainter.State.Success) -> Unit = {},
    onError: () -> Unit = {},
) {
    var alignment by remember(url) { mutableStateOf<Alignment>(Alignment.Center) }
    AsyncImage(
        model = rememberImageModel(url),
        contentDescription = null,
        contentScale = contentScale,
        alignment = alignment,
        onSuccess = { success ->
            val size = success.painter.intrinsicSize
            if (contentScale == ContentScale.Crop && size.height > size.width) {
                alignment = PortraitAlignment
            }
            onSuccess(success)
        },
        onError = { onError() },
        modifier = Modifier.fillMaxSize()
    )
}
