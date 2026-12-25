package com.cherryzp.animalshelter.di

import com.cherryzp.animalshelter.data.api.ApiEndpoint

/**
 * 앱 모듈(:androidApp, :webApp)이 :shared에 넘기는 시작 설정.
 * `versionName`은 플랫폼마다 앱 모듈이 알고 있어 여기로 받는다([PlatformInfo]).
 * `relayBaseUrl`은 디버그 설정의 "중계 서버" 선택지(브리핑 B2). 없으면 그 선택지를 숨긴다.
 * `shareBaseUrl`은 공유 링크의 앞부분(`<shareBaseUrl>/a/<구조번호>`, 4a S4). 비거나 없으면 공유 버튼이 없다 —
 * Android `BuildConfig.SHARE_BASE_URL`(Gradle `shareHost`), 웹은 같은 origin이면 `location.origin`.
 * `contactEmail`은 문의 받을 메일 주소(Gradle `contactEmail`). 비면 문의 화면에 메일 묶음이 없다.
 * `isWeb`은 브라우저에서 도는지 — 개인 정보 보호 창처럼 저장을 막는 곳이 있어 북마크 실패 안내가 다르다.
 */
data class AppConfig(
    val endpoint: ApiEndpoint,
    val isDebug: Boolean,
    val versionName: String,
    val relayBaseUrl: String? = null,
    val shareBaseUrl: String? = null,
    val contactEmail: String? = null,
    val isWeb: Boolean = false,
) {
    /** 공고 하나의 공유 링크. 공유 주소가 없으면 null. */
    fun shareLink(desertionNo: String): String? = shareBaseUrl?.trim()?.trimEnd('/')
        ?.takeIf(String::isNotEmpty)?.let { "$it/a/$desertionNo" }
}
