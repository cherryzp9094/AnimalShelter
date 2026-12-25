package com.cherryzp.animalshelter.platform

/**
 * 앱 밖으로 나가는 동작(브리핑 B3). 화면(Composable)이 부르고 결과를 ViewModel에 알린다 — ViewModel은 부르지 않는다.
 * `false`면 화면이 `external_open_failed`를, [CopyFeedback.FAILED]면 `copy_failed`를 보인다(R7).
 */
expect object ExternalActions {
    /** 전화 앱을 번호가 채워진 상태로 연다(바로 걸지 않는다). 열 앱이 없으면 false. */
    fun dial(tel: String): Boolean

    /** 메일 앱을 받는 사람·제목·본문이 채워진 상태로 연다(보내지 않는다). 열 앱이 없으면 false. */
    fun mail(address: String, subject: String, body: String): Boolean

    /** 브라우저(웹은 새 탭)로 연다. 열 수 없으면 false. */
    fun openUrl(url: String): Boolean

    /** 지도 앱(웹은 Google 지도 새 탭)으로 좌표를 연다. 열 수 없으면 false. */
    fun openMap(lat: Double, lng: Double, label: String): Boolean

    /** 글자를 클립보드에 복사하고 앱이 확인 문구를 내야 하는지를 알린다(웹은 브라우저가 답한 뒤). */
    fun copyText(text: String, onResult: (CopyFeedback) -> Unit)

    /**
     * 공유(4a S1). Android는 공유 시트(`ACTION_SEND` 본문 + 줄바꿈 + 주소, `EXTRA_TITLE` 제목), 웹은
     * `navigator.share({title, text, url})`(결과·취소는 기다리지 않는다), 없으면 클립보드에 본문 + 주소.
     */
    fun share(title: String, text: String, url: String, onResult: (ShareResult) -> Unit)
}

/** [ExternalActions.share]의 결과. [COPIED]면 화면이 `share_copied`, [FAILED]면 `copy_failed`. */
enum class ShareResult { SHEET_SHOWN, COPIED, FAILED }
