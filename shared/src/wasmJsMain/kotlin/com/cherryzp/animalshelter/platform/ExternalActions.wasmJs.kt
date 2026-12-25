package com.cherryzp.animalshelter.platform

// `noopener`를 창 기능 문자열로 주면 window.open이 늘 null을 돌려줘 성공을 알 수 없다 — 열고 나서 opener를 끊는다.
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    "(url) => { const w = window.open(url, '_blank'); if (!w) return false; w.opener = null; return true; }"
)
private external fun openInNewTab(url: String): Boolean

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(url) => { window.location.href = url; }")
private external fun navigateTo(url: String)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(text) => encodeURIComponent(text)")
private external fun encodeUriComponent(text: String): String

// 쓰기는 비동기(Promise)라 끝난 뒤 알린다. 클립보드 API가 없거나(비보안 문맥) 브라우저가 거절하면 false.
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    "(text, done) => { " +
        "if (!navigator.clipboard || !navigator.clipboard.writeText) { done(false); return; } " +
        "navigator.clipboard.writeText(text).then(() => done(true), () => done(false)); }"
)
private external fun writeClipboard(text: String, done: (Boolean) -> Unit)

// 공유 시트(navigator.share)가 있고 canShare가 거절하지 않으면 부른다. 결과(취소 포함)는 기다리지 않는다.
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    "(title, text, url) => { if (!navigator.share) return false; " +
        "const data = { title, text, url }; " +
        "if (navigator.canShare && !navigator.canShare(data)) return false; " +
        "navigator.share(data).catch(() => {}); return true; }"
)
private external fun webShare(title: String, text: String, url: String): Boolean

actual object ExternalActions {
    // 휴대폰 브라우저는 전화 앱을, 데스크톱은 연결된 앱(있으면)을 연다. 브라우저는 결과를 알려 주지 않는다.
    actual fun dial(tel: String): Boolean {
        navigateTo("tel:$tel")
        return true
    }

    // 메일 앱이 없는 컴퓨터에서는 아무 일도 없을 수 있다 — 화면이 주소와 복사 버튼을 함께 보인다.
    actual fun mail(address: String, subject: String, body: String): Boolean {
        navigateTo(
            "mailto:$address?subject=${encodeUriComponent(
                subject
            )}&body=${encodeUriComponent(body)}"
        )
        return true
    }

    actual fun openUrl(url: String): Boolean = openInNewTab(url)

    actual fun openMap(lat: Double, lng: Double, label: String): Boolean =
        openInNewTab("https://www.google.com/maps?q=$lat,$lng")

    actual fun copyText(text: String, onResult: (CopyFeedback) -> Unit) = writeClipboard(text) {
        onResult(if (it) CopyFeedback.NEEDS_APP_MESSAGE else CopyFeedback.FAILED)
    }

    actual fun share(title: String, text: String, url: String, onResult: (ShareResult) -> Unit) {
        if (webShare(title, text, url)) {
            onResult(ShareResult.SHEET_SHOWN)
        } else {
            writeClipboard("$text\n$url") {
                onResult(if (it) ShareResult.COPIED else ShareResult.FAILED)
            }
        }
    }
}
