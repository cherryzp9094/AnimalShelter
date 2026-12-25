package com.cherryzp.animalshelter.ui.info

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.privacy_collect_body
import com.cherryzp.animalshelter.resources.privacy_collect_title
import com.cherryzp.animalshelter.resources.privacy_device_body
import com.cherryzp.animalshelter.resources.privacy_device_title
import com.cherryzp.animalshelter.resources.privacy_leave_body
import com.cherryzp.animalshelter.resources.privacy_leave_title
import com.cherryzp.animalshelter.resources.privacy_maker_body
import com.cherryzp.animalshelter.resources.privacy_maker_title
import com.cherryzp.animalshelter.resources.privacy_network_body
import com.cherryzp.animalshelter.resources.privacy_network_title
import com.cherryzp.animalshelter.resources.privacy_remove_body
import com.cherryzp.animalshelter.resources.privacy_remove_title
import com.cherryzp.animalshelter.resources.privacy_source_body
import com.cherryzp.animalshelter.resources.privacy_source_title
import com.cherryzp.animalshelter.resources.title_contact
import com.cherryzp.animalshelter.resources.title_privacy
import com.cherryzp.animalshelter.ui.detail.SoftButton
import com.cherryzp.animalshelter.ui.theme.AnimalShelterTheme
import org.jetbrains.compose.resources.stringResource

private val sections = listOf(
    Res.string.privacy_collect_title to Res.string.privacy_collect_body,
    Res.string.privacy_device_title to Res.string.privacy_device_body,
    Res.string.privacy_network_title to Res.string.privacy_network_body,
    Res.string.privacy_leave_title to Res.string.privacy_leave_body,
    Res.string.privacy_maker_title to Res.string.privacy_maker_body,
    Res.string.privacy_source_title to Res.string.privacy_source_body
)

/**
 * 개인정보 안내(상태 없는 정적 화면). 같은 내용이 앱 없이 열리는 `webApp`의 `privacy.html`에도 있다 — 고칠 때 함께 고친다.
 */
@Composable
fun PrivacyScreen(onBack: () -> Unit, onOpenContact: () -> Unit, modifier: Modifier = Modifier) {
    InfoPage(title = stringResource(Res.string.title_privacy), onBack = onBack, modifier) {
        sections.forEach { (title, body) ->
            InfoSection(stringResource(title), stringResource(body))
        }
        InfoSection(
            stringResource(Res.string.privacy_remove_title),
            stringResource(Res.string.privacy_remove_body)
        ) {
            SoftButton(text = stringResource(Res.string.title_contact), onClick = onOpenContact)
        }
    }
}

@Preview
@Composable
private fun PrivacyScreenPreview() {
    AnimalShelterTheme { PrivacyScreen(onBack = {}, onOpenContact = {}) }
}
