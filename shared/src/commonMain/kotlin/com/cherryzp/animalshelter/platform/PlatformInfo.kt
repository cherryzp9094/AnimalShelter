package com.cherryzp.animalshelter.platform

/** 실행 중인 플랫폼 정보(설정 화면·공유 문구용). */
expect class PlatformInfo(versionName: String) {
    /** 예: "Android 17", "Web" */
    val name: String

    /** 앱 버전 이름(예: 2.0.0) */
    val versionName: String
}

/** 기기가 스스로 "오프라인"이라고 아는지. 모르면 false(온라인이라는 뜻은 아니다). */
expect fun isKnownOffline(): Boolean
