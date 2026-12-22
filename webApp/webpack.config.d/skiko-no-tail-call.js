// Safari 27.2 흰 화면 우회(WebKit 329421) — 설명은 webApp/webpack/skiko-no-tail-call.cjs
config.module.rules.push({
    test: /[\\/]skiko(d8)?\.mjs$/,
    use: [{ loader: require("path").resolve(__dirname, "../../../../webApp/webpack/skiko-no-tail-call.cjs") }],
});
