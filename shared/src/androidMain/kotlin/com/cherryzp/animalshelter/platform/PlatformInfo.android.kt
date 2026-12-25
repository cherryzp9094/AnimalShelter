package com.cherryzp.animalshelter.platform

import android.os.Build

actual class PlatformInfo actual constructor(actual val versionName: String) {
    actual val name: String = "Android ${Build.VERSION.RELEASE}"
}

// 네트워크 상태 권한을 늘리지 않는다 — 모른다고 답한다.
actual fun isKnownOffline(): Boolean = false
