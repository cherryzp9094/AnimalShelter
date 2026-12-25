package com.cherryzp.animalshelter.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.about_licenses
import com.cherryzp.animalshelter.resources.app_name
import com.cherryzp.animalshelter.resources.title_bookmarks
import com.cherryzp.animalshelter.resources.title_contact
import com.cherryzp.animalshelter.resources.title_detail
import com.cherryzp.animalshelter.resources.title_filter
import com.cherryzp.animalshelter.resources.title_photos
import com.cherryzp.animalshelter.resources.title_privacy
import com.cherryzp.animalshelter.resources.title_settings
import com.cherryzp.animalshelter.resources.title_shelter
import org.jetbrains.compose.resources.stringResource

/** 브라우저 탭 제목(접근성 A11Y-12): "화면 이름 - 앱 이름", 목록은 앱 이름만. */
@Composable
internal fun documentTitle(key: NavKey?): String {
    val appName = stringResource(Res.string.app_name)
    val screen = when (key) {
        is AnimalDetailKey -> Res.string.title_detail
        is PhotoViewerKey -> Res.string.title_photos
        is ShelterInfoKey -> Res.string.title_shelter
        FilterKey -> Res.string.title_filter
        BookmarkListKey -> Res.string.title_bookmarks
        SettingsKey -> Res.string.title_settings
        LicensesKey -> Res.string.about_licenses
        is ContactKey -> Res.string.title_contact
        PrivacyKey -> Res.string.title_privacy
        else -> return appName
    }
    return "${stringResource(screen)} - $appName"
}
