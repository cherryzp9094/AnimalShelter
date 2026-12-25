package com.cherryzp.animalshelter.ui.common

import com.cherryzp.animalshelter.model.Animal
import com.cherryzp.animalshelter.model.Neutered
import com.cherryzp.animalshelter.model.Sex
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.age_under_two_months
import com.cherryzp.animalshelter.resources.age_under_two_months_short
import com.cherryzp.animalshelter.resources.age_year
import com.cherryzp.animalshelter.resources.card_received
import com.cherryzp.animalshelter.resources.card_received_year
import com.cherryzp.animalshelter.resources.neuter_no
import com.cherryzp.animalshelter.resources.neuter_unknown
import com.cherryzp.animalshelter.resources.neuter_yes
import com.cherryzp.animalshelter.resources.sex_female
import com.cherryzp.animalshelter.resources.sex_male
import com.cherryzp.animalshelter.resources.sex_unknown
import com.cherryzp.animalshelter.resources.weight_kg
import com.cherryzp.animalshelter.resources.weight_kg_range
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

// 동물 문구·숫자 서식(순수 함수, 두 로케일 같음). 문장부호 " · "·", "는 코드에 둔다(브리핑 P12).

/** 부분을 잇는 구분자(제목·보호소 줄·특징). */
const val PART_SEPARATOR = " · "

/** 세 자리마다 쉼표(7544 → "7,544"). 두 로케일 같다. */
fun formatCount(value: Int): String {
    val digits = abs(value.toLong()).toString()
    val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
    return if (value < 0) "-$grouped" else grouped
}

/** 체중 숫자(소수 둘째 자리까지, 끝의 0은 뺀다): 5.0 → "5", 2.90 → "2.9", 0.25 → "0.25". */
fun formatWeight(kg: Double): String {
    val hundredths = (kg * 100).roundToLong()
    val whole = hundredths / 100
    val fraction = (hundredths % 100).toString().padStart(2, '0').trimEnd('0')
    return if (fraction.isEmpty()) whole.toString() else "$whole.$fraction"
}

/** 날짜: 올해면 "MM-dd", 아니면 "yyyy-MM-dd". */
fun formatShortDate(date: LocalDate, today: LocalDate): String {
    val monthDay = "${date.month.number.pad2()}-${date.day.pad2()}"
    return if (date.year == today.year) monthDay else "${date.year}-$monthDay"
}

private fun Int.pad2(): String = toString().padStart(2, '0')

/** 성별 문구. */
fun Sex.toUiText(): UiText = when (this) {
    Sex.MALE -> uiText(Res.string.sex_male)
    Sex.FEMALE -> uiText(Res.string.sex_female)
    Sex.UNKNOWN -> uiText(Res.string.sex_unknown)
}

/** 중성화 문구. */
fun Neutered.toUiText(): UiText = when (this) {
    Neutered.YES -> uiText(Res.string.neuter_yes)
    Neutered.NO -> uiText(Res.string.neuter_no)
    Neutered.UNKNOWN -> uiText(Res.string.neuter_unknown)
}

/**
 * 제목 부분(브리핑 P10): 품종명 · 성별 · `age_year` · (60일 미만이면) `age_under_two_months`.
 * 있는 것만 — 빈 칸이 생기지 않게 리소스 하나(`card_title`)로 묶지 않는다. 카드 접근성 문장·사진 뷰어 제목·
 * (Phase 4) 공유 제목이 쓴다. 카드 글자는 [breedText]·[cardFactParts]로 나눠 보인다(F1).
 */
fun Animal.titleParts(): List<UiText> = buildList {
    breedText()?.let { add(UiText.Raw(it)) }
    sex?.let { add(it.toUiText()) }
    birthYear?.let { add(uiText(Res.string.age_year, it)) }
    if (isUnderTwoMonths) add(uiText(Res.string.age_under_two_months))
}

/** 카드 1행: 품종명(앞뒤 공백 제거). 없으면 null(행을 뺀다). */
fun Animal.breedText(): String? = kindName?.trim()?.takeIf { it.isNotEmpty() }

/**
 * 카드 2행(중간 검토 F1): 성별 · 나이 · 체중([weightUiText]). 있는 것만. 사진이 보여 주지 못하는 성별·나이를
 * 품종과 다른 줄에 두어 2열에서도 잘리지 않게 한다.
 * - 성별은 수컷·암컷만 — `Sex.UNKNOWN`("성별 미상")은 칸을 쓰지 않는다(5a-fixes3 N14). 제목([titleParts] —
 *   카드 접근성 문장·사진 뷰어·공유 제목)과 상세 성별 행에는 그대로 "성별 미상"이 있다.
 * - 나이는 60일 미만이면 `age_under_two_months_short`("60일 미만" — 원본 표기 `60일미만`과 같은 말) 하나, 아니면
 *   `age_year`(5a-live M7 — 연도는 올해·지난해라 더 알려 주는 것이 없고, 덧붙이면 2열에서 "미만"과 체중이 잘렸다).
 *   제목은 그대로 연도와 "생후 2개월 미만"을 둘 다 둔다.
 * - 이유: 360dp 폰 2열 카드의 글 폭은 136dp다. bodySmall 12sp에 자간 0.4sp × 글자 수까지 넣어 재면
 *   "암컷 · 2개월 미만 · 0.72kg"이 137.1dp로 넘쳤고, 원본 3,000건 중 17%의 2행이 넘쳤다(거의 절반이 성별 미상,
 *   +26dp). 둘을 바꾸면 0.7%(범위 체중·10kg 이상 소수 둘째 자리)로 줄고 375dp 이상은 0이다
 *   (`docs/design/reports/phase5a.md` 15.3). 폭을 다시 잴 때는 자간을 넣는다.
 */
fun Animal.cardFactParts(): List<UiText> = buildList {
    sex?.takeIf { it != Sex.UNKNOWN }?.let { add(it.toUiText()) }
    if (isUnderTwoMonths) {
        add(uiText(Res.string.age_under_two_months_short))
    } else {
        birthYear?.let { add(uiText(Res.string.age_year, it)) }
    }
    weightUiText()?.let { add(it) }
}

/**
 * 체중 글(카드 2행·상세 요약이 같이 쓴다, 02-data 5.1): 범위형이면 `weight_kg_range`("2~2.5kg"), 아니면
 * `weight_kg`. 읽을 수 없는 체중(0·100kg 초과·형식 밖)은 null — 원문을 대신 보이지 않는다(5a-live M1).
 */
fun Animal.weightUiText(): UiText? {
    val kg = weightKg ?: return null
    val max = weightMaxKg
    return if (max != null) {
        uiText(Res.string.weight_kg_range, formatWeight(kg), formatWeight(max))
    } else {
        uiText(Res.string.weight_kg, formatWeight(kg))
    }
}

/** 카드 4행(1열만): 색상 · 특징. 있는 것만. */
fun Animal.appearanceParts(): List<UiText> = buildList {
    color?.trim()?.takeIf { it.isNotEmpty() }?.let { add(UiText.Raw(it)) }
    specialMark.meaningfulText()?.let { add(UiText.Raw(it)) }
}

/**
 * 글자나 숫자가 하나라도 있는 값만(앞뒤 공백 제거). 실측에 특징이 "."처럼 문장부호뿐인 공고가 있다 —
 * 카드·상세에 빈 점이 보이지 않게 뺀다.
 */
fun String?.meaningfulText(): String? =
    this?.trim()?.takeIf { text -> text.any { it.isLetterOrDigit() } }

/** 연속 공백(줄바꿈·탭 포함)을 하나로 줄이고 앞뒤를 자른다. 비면 null. 주소 원문용(중간 검토 F9). */
fun String?.collapseSpaces(): String? =
    this?.replace(WHITESPACE_RUN, " ")?.trim()?.takeIf { it.isNotEmpty() }

private val WHITESPACE_RUN = Regex("""\s+""")

/** "일요일+공휴일" → "일요일, 공휴일": 원문의 `+` 구분자를 ", "로(구조 대상·휴무일, F9). 빈 부분은 뺀다. */
fun String?.plusSeparated(): String? = this?.split('+')?.mapNotNull { part ->
    part.trim().takeIf { it.isNotEmpty() }
}?.joinToString(", ")?.ifEmpty { null }

/** 보호소 줄: 관할 기관 · 보호소 이름. 둘 다 없으면 null. */
fun Animal.shelterLine(): String? = listOfNotNull(
    shelter.orgName?.trim()?.takeIf { it.isNotEmpty() },
    shelter.name?.trim()?.takeIf { it.isNotEmpty() }
).joinToString(PART_SEPARATOR).ifEmpty { null }

/**
 * 카드 3행의 지역: 관할 기관 이름을 짧게 줄인다. 도 이름은 뺀다("경상남도 사천시" → "사천시"). 특별시·광역시는
 * 구 이름만으로 어디인지 모르므로 앞에 짧은 이름을 둔다("부산광역시 수영구" → "부산 수영구"). 시군구가 없으면
 * 시도 이름(제주·세종은 짧게).
 */
fun Animal.regionText(): String? {
    val parts = shelter.orgName.collapseSpaces()?.split(' ') ?: return null
    val sido = parts.first()
    val rest = parts.drop(1).joinToString(" ")
    // 제주·세종은 시군구 없이 오는 일이 많다. 긴 원문이면 카드 한 줄을 넘긴다
    if (rest.isEmpty()) return SHORT_SIDO_NAMES[sido] ?: sido
    if (sido == MERGED_JEONNAM_GWANGJU) return if (rest.endsWith("구")) "광주 $rest" else rest
    val city = METROPOLITAN_SUFFIXES.firstOrNull { sido.endsWith(it) }
    return when {
        city != null -> "${sido.removeSuffix(city)} $rest"
        sido.endsWith("도") -> rest
        else -> "$sido $rest"
    }
}

/** 전남과 광주를 합친 이름 — 구는 광주에만 있다. */
private const val MERGED_JEONNAM_GWANGJU = "전남광주통합특별시"

private val METROPOLITAN_SUFFIXES = listOf("특별자치시", "특별시", "광역시")

/** 카드 3행의 접수 날짜: "12월 20일 접수", 올해가 아니면 연도까지. */
fun Animal.receivedText(today: LocalDate): UiText? {
    val date = happenDate ?: return null
    val month = date.month.number
    return if (date.year == today.year) {
        uiText(Res.string.card_received, month, date.day)
    } else {
        uiText(Res.string.card_received_year, date.year, month, date.day)
    }
}

/**
 * 카드 접근성 한 문장(브리핑 P10, 06 6절): 제목 부분 · 보호소 줄 · 접수 날짜 · (1열 카드면) 발견 장소 · 상태 ·
 * (북마크면) 북마크됨을 ", "로 잇는다. 보호소 줄의 " · "는 띄어쓰기로 읽는다. 빈 것은 뺀다.
 */
fun cardA11ySentence(
    title: List<String>,
    shelterLine: String?,
    status: String,
    bookmarked: String?,
    happenPlace: String? = null,
    received: String? = null,
): String = buildList {
    addAll(title)
    shelterLine?.let { add(it.replace(PART_SEPARATOR, " ")) }
    received?.let { add(it) }
    happenPlace?.let { add(it) }
    add(status)
    bookmarked?.let { add(it) }
}.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")

private val SHORT_SIDO_NAMES = mapOf("제주특별자치도" to "제주", "세종특별자치시" to "세종")
