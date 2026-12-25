package com.cherryzp.animalshelter.platform

actual class PlatformInfo actual constructor(actual val versionName: String) {
    actual val name: String = "Web"
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("() => navigator.onLine === false")
private external fun browserIsOffline(): Boolean

actual fun isKnownOffline(): Boolean = browserIsOffline()
