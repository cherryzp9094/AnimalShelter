package com.cherryzp.animalshelter.ui.common

import com.cherryzp.animalshelter.data.api.ApiEndpoint
import com.cherryzp.animalshelter.data.repository.ImageUrlPolicy
import com.cherryzp.animalshelter.model.Animal
import com.cherryzp.animalshelter.model.Bookmark
import com.cherryzp.animalshelter.model.SeoulTimeZone
import com.cherryzp.animalshelter.model.isEndedByDeath
import com.cherryzp.animalshelter.model.statusOn
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.bookmark_saved_info
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toLocalDateTime

/**
 * [Animal] → [AnimalCardUi]. `today`는 `clock.todayInSeoul()`, `endpoint`는 `EndpointSelector.current()`
 * (Relay면 사진이 중계 `/img`를 거친다, 02-data 5.3).
 */
fun Animal.toCardUi(today: LocalDate, endpoint: ApiEndpoint, isBookmarked: Boolean): AnimalCardUi =
    AnimalCardUi(
        desertionNo = desertionNo,
        happenDate = happenDate,
        photoUrl = photos.firstOrNull()?.let { ImageUrlPolicy.displayUrl(it, endpoint) },
        kind = kind,
        status = statusOn(today).toStatusUi(),
        breed = breedText(),
        facts = cardFactParts(),
        region = regionText(),
        received = receivedText(today),
        shelterLine = shelterLine(),
        appearance = appearanceParts(),
        happenPlace = happenPlace.collapseSpaces(),
        titleParts = titleParts(),
        isBookmarked = isBookmarked,
        endedByDeath = isEndedByDeath()
    )

/** 북마크 → 카드. 스냅샷을 오늘 받지 않았으면 그 날짜를 카드에 적는다(상태가 그새 바뀌었을 수 있다). */
fun Bookmark.toCardUi(today: LocalDate, endpoint: ApiEndpoint): AnimalCardUi {
    val fetchedOn = fetchedAt.toLocalDateTime(SeoulTimeZone).date
    return animal.toCardUi(today, endpoint, isBookmarked = true).copy(
        savedInfo = if (fetchedOn < today) {
            uiText(Res.string.bookmark_saved_info, formatShortDate(fetchedOn, today))
        } else {
            null
        }
    )
}
