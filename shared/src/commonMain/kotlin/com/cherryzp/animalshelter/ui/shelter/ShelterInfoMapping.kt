package com.cherryzp.animalshelter.ui.shelter

import com.cherryzp.animalshelter.model.ShelterInfo
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.label_adoption_hours_weekday
import com.cherryzp.animalshelter.resources.label_adoption_hours_weekend
import com.cherryzp.animalshelter.resources.label_closed_day
import com.cherryzp.animalshelter.resources.label_hours_weekday
import com.cherryzp.animalshelter.resources.label_hours_weekend
import com.cherryzp.animalshelter.resources.label_org_name
import com.cherryzp.animalshelter.resources.label_shelter_type
import com.cherryzp.animalshelter.resources.label_vehicles
import com.cherryzp.animalshelter.resources.room_breeding
import com.cherryzp.animalshelter.resources.room_feed
import com.cherryzp.animalshelter.resources.room_medical
import com.cherryzp.animalshelter.resources.room_quarantine
import com.cherryzp.animalshelter.resources.shelter_no_date_notice
import com.cherryzp.animalshelter.resources.shelter_stale_notice
import com.cherryzp.animalshelter.resources.staff_keepers
import com.cherryzp.animalshelter.resources.staff_vets
import com.cherryzp.animalshelter.ui.common.UiText
import com.cherryzp.animalshelter.ui.common.collapseSpaces
import com.cherryzp.animalshelter.ui.common.pluralText
import com.cherryzp.animalshelter.ui.common.plusSeparated
import com.cherryzp.animalshelter.ui.common.uiText
import com.cherryzp.animalshelter.ui.detail.DetailRow
import com.cherryzp.animalshelter.ui.detail.mapTarget
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.StringResource

/** 기준일이 이만큼 지나면 "오래된 정보일 수 있어요"(03 2.6). */
private const val STALE_YEARS = 2

private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

/** 시설 줄(B7 — `label_staff`·`label_rooms`는 만들지 않는다): 있는 수만 부분으로. */
fun ShelterInfo.facilityLines(): List<List<UiText>> = listOf(
    listOfNotNull(
        vetCount?.let { pluralText(Res.plurals.staff_vets, it) },
        keeperCount?.let { pluralText(Res.plurals.staff_keepers, it) }
    ),
    listOfNotNull(
        roomCounts?.medical?.let { uiText(Res.string.room_medical, it) },
        roomCounts?.breeding?.let { uiText(Res.string.room_breeding, it) },
        roomCounts?.quarantine?.let { uiText(Res.string.room_quarantine, it) },
        roomCounts?.feedStorage?.let { uiText(Res.string.room_feed, it) }
    ),
    listOfNotNull(vehicleCount?.let { pluralText(Res.plurals.label_vehicles, it) })
).filter { it.isNotEmpty() }

/** 데이터 기준일(`yyyy-mm-dd`)이 [STALE_YEARS]년 넘게 지났는가. 읽지 못하면 false. */
fun isShelterDataOld(dataDate: String?, today: LocalDate): Boolean {
    val text = dataDate.clean()?.take(10) ?: return false
    val date = try {
        LocalDate.parse(text)
    } catch (_: IllegalArgumentException) {
        return false
    }
    return date.plus(STALE_YEARS, DateTimeUnit.YEAR) < today
}

/** 운영시간 자료를 그대로 믿기 어려울 때의 안내: 기준일이 오래됐거나 아예 없다. 괜찮으면 null. */
fun shelterDataNotice(dataDate: String?, today: LocalDate): UiText? {
    val date = dataDate.clean() ?: return uiText(Res.string.shelter_no_date_notice)
    return if (isShelterDataOld(date, today)) {
        uiText(Res.string.shelter_stale_notice, date.take(10))
    } else {
        null
    }
}

private fun String.digits(): String = filter(Char::isDigit)

private fun row(label: StringResource, value: UiText, numeric: Boolean = false) =
    DetailRow(uiText(label), listOf(value), numeric = numeric)

private fun row(label: StringResource, value: String?) =
    value.clean()?.let { row(label, UiText.Raw(it)) }

/**
 * [ShelterInfo] → [ShelterInfoUi]. 전화는 공고에 적힌 값(`noticeTel`)이 먼저다 — 공고가 더 최근 자료다.
 * 보호소 정보의 번호가 다르면 [ShelterInfoUi.otherTel]로 함께 보인다.
 */
fun ShelterInfo.toUi(noticeTel: String?): ShelterInfoUi = ShelterInfoUi(
    header = listOfNotNull(
        row(Res.string.label_shelter_type, division),
        row(Res.string.label_org_name, orgName)
    ),
    tel = noticeTel.clean() ?: tel.clean(),
    otherTel = tel.clean()?.takeIf {
        val notice = noticeTel.clean()
        notice != null && notice.digits() != it.digits()
    },
    roadAddress = roadAddress.collapseSpaces(),
    jibunAddress = jibunAddress.collapseSpaces(),
    map = mapTarget(),
    hours = listOfNotNull(
        weekdayHours?.let { row(Res.string.label_hours_weekday, it.toUiText(), numeric = true) },
        weekendHours?.let { row(Res.string.label_hours_weekend, it.toUiText(), numeric = true) },
        weekdayAdoptionHours?.let {
            row(Res.string.label_adoption_hours_weekday, it.toUiText(), numeric = true)
        },
        weekendAdoptionHours?.let {
            row(Res.string.label_adoption_hours_weekend, it.toUiText(), numeric = true)
        },
        row(Res.string.label_closed_day, closedDay.plusSeparated())
    ),
    targetAnimals = targetAnimals.plusSeparated(),
    facilities = facilityLines(),
    designatedOn = designatedOn.clean(),
    dataDate = dataDate.clean()
)
