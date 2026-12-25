import java.util.Properties
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

/**
 * 웹 번들에 넣을 상수(`WebConfig`)를 만든다. 중계 서버 주소, 앱 버전, 문의 메일만 들어간다.
 * 공공데이터 인증키는 이 경로로 절대 들어가지 않는다(웹은 중계 서버가 키를 붙인다).
 */
abstract class GenerateWebConfigTask : DefaultTask() {
    @get:Input
    abstract val relayBaseUrl: Property<String>

    @get:Input
    abstract val versionName: Property<String>

    @get:Input
    abstract val contactEmail: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        fun String.escaped() = replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")
        val file = outputDir.get().file("com/cherryzp/animalshelter/web/WebConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |// 생성 파일: ./gradlew :webApp:generateWebConfig. 직접 고치지 않는다.
            |package com.cherryzp.animalshelter.web
            |
            |object WebConfig {
            |    /** 중계 서버 주소. 빈 문자열이면 같은 origin의 상대 경로(/api, /img)를 쓴다. */
            |    const val RELAY_BASE_URL: String = "${relayBaseUrl.get().escaped()}"
            |
            |    /** 앱 버전 이름(libs.versions.toml의 appVersionName) */
            |    const val VERSION_NAME: String = "${versionName.get().escaped()}"
            |
            |    /** 문의 받을 메일 주소. 비면 메일 안내가 없다. */
            |    const val CONTACT_EMAIL: String = "${contactEmail.get().escaped()}"
            |}
            |
            """.trimMargin()
        )
    }
}

// 우선순위: -PrelayBaseUrl(빈 값 허용) → local.properties의 RELAY_BASE_URL → http://localhost:8788
// local.properties에서는 RELAY_BASE_URL 한 줄만 꺼낸다.
val localRelayBaseUrl: Provider<String> = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .map { text ->
        Properties().apply { load(text.reader()) }.getProperty("RELAY_BASE_URL").orEmpty()
    }
    .filter { it.isNotEmpty() }

val contactEmailValue: Provider<String> = providers.gradleProperty("contactEmail").orElse("")

val generateWebConfig = tasks.register<GenerateWebConfigTask>("generateWebConfig") {
    relayBaseUrl.set(
        providers.gradleProperty("relayBaseUrl")
            .orElse(localRelayBaseUrl)
            .orElse("http://localhost:8788")
    )
    versionName.set(libs.versions.appVersionName)
    contactEmail.set(contactEmailValue.map { it.trim() })
    outputDir.set(layout.buildDirectory.dir("generated/webConfig/kotlin"))
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "animalshelter.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain {
            kotlin.srcDir(generateWebConfig.flatMap { it.outputDir })
            dependencies {
                implementation(projects.shared)
                implementation(libs.compose.ui)
                // 첫 화면 전에 글꼴을 미리 받는다(preloadFont — 웹 전용 API, 4a H2). 카탈로그에 있던 것, 버전 그대로
                implementation(libs.compose.components.resources)
            }
        }
    }
}

// 앱 없이도 열리는 개인정보 안내(/privacy). 문의 메일이 있을 때만 그 줄을 넣는다.
tasks.named<ProcessResources>("wasmJsProcessResources") {
    val email = contactEmailValue.get().trim()
    val contactLine = if (email.isEmpty()) {
        ""
    } else {
        "<p>메일 <a href=\"mailto:$email\">$email</a></p>"
    }
    inputs.property("contactLine", contactLine)
    filesMatching("privacy.html") { expand("contactLine" to contactLine) }
}
