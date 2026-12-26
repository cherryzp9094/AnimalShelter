@file:OptIn(ExperimentalWasmJsInterop::class)

package com.cherryzp.animalshelter.web

/**
 * 아이폰·아이패드에서 상태 표시줄을 누르면 [callback]. iOS는 누름을 알려 주지 않고 문서만 맨 위로 올린다. 앱 화면은
 * 캔버스 안에서 스크롤해 문서가 움직일 일이 없으므로, 문서를 1px 내려 두고 저절로 0으로 돌아가면 누름으로 본다.
 * 손가락이 닿아 있거나 뗀 직후, 창 크기·키보드·뒤로 가기·탭 전환 직후의 0은 누름이 아니라서 무시하고 1px만 되돌린다.
 * 다른 브라우저(`-webkit-touch-callout`은 iOS에만 있다)에서는 아무것도 하지 않는다.
 */
@JsFun(
    """(callback) => {
        if (!CSS.supports('-webkit-touch-callout', 'none')) return;
        const spacer = document.createElement('div');
        spacer.style.height = '1px';
        spacer.setAttribute('aria-hidden', 'true');
        document.body.appendChild(spacer);
        let touching = false;
        let quietUntil = 0;
        const nudge = () => { if (!touching && window.scrollY < 1) window.scrollTo(0, 1); };
        const quiet = (ms) => {
            quietUntil = Math.max(quietUntil, performance.now() + ms);
            setTimeout(nudge, ms);
        };
        const touch = (event) => {
            touching = event.touches.length > 0;
            if (!touching) quiet(300);
        };
        const passive = { capture: true, passive: true };
        ['touchstart', 'touchend', 'touchcancel'].forEach(
            (type) => window.addEventListener(type, touch, passive));
        ['resize', 'orientationchange', 'popstate', 'pageshow', 'focusin', 'focusout'].forEach(
            (type) => window.addEventListener(type, () => quiet(700), passive));
        document.addEventListener('visibilitychange', () => quiet(700));
        window.addEventListener('scroll', (event) => {
            if (event.target !== document || window.scrollY > 0) return;
            if (!touching && performance.now() > quietUntil) callback();
            setTimeout(nudge, 300);
        }, passive);
        quiet(700);
    }"""
)
external fun listenStatusBarTap(callback: () -> Unit)
