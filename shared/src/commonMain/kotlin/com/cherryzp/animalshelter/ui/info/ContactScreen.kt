package com.cherryzp.animalshelter.ui.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cherryzp.animalshelter.platform.CopyFeedback
import com.cherryzp.animalshelter.platform.ExternalActions
import com.cherryzp.animalshelter.resources.Res
import com.cherryzp.animalshelter.resources.action_copy_mail
import com.cherryzp.animalshelter.resources.action_official_site
import com.cherryzp.animalshelter.resources.action_write_mail
import com.cherryzp.animalshelter.resources.contact_copied
import com.cherryzp.animalshelter.resources.contact_mail_subject
import com.cherryzp.animalshelter.resources.contact_mail_subject_notice
import com.cherryzp.animalshelter.resources.contact_notice_no
import com.cherryzp.animalshelter.resources.contact_service_body
import com.cherryzp.animalshelter.resources.contact_service_title
import com.cherryzp.animalshelter.resources.contact_shelter_body
import com.cherryzp.animalshelter.resources.contact_shelter_title
import com.cherryzp.animalshelter.resources.copy_failed
import com.cherryzp.animalshelter.resources.external_open_failed
import com.cherryzp.animalshelter.resources.title_contact
import com.cherryzp.animalshelter.ui.common.BottomBarButtonHeight
import com.cherryzp.animalshelter.ui.common.MessageIds
import com.cherryzp.animalshelter.ui.common.MessageSnackbarEffect
import com.cherryzp.animalshelter.ui.common.OFFICIAL_SITE_URL
import com.cherryzp.animalshelter.ui.common.UiMessage
import com.cherryzp.animalshelter.ui.common.clearIfShown
import com.cherryzp.animalshelter.ui.common.outerFocusRing
import com.cherryzp.animalshelter.ui.common.uiText
import com.cherryzp.animalshelter.ui.detail.SoftButton
import com.cherryzp.animalshelter.ui.theme.AnimalShelterTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 문의하기(정적 화면이라 ViewModel이 없다). 공고 원본을 고치는 곳은 보호소라 그 길을 먼저 알리고, 이 서비스의 일은 메일로 받는다.
 * @param email 문의 받을 주소. 비면 메일 묶음을 보이지 않는다
 * @param noticeNo 상세에서 열었으면 그 공고 번호 — 화면에 보이고 메일에도 채운다
 */
@Composable
fun ContactScreen(
    email: String,
    noticeNo: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val messages = remember { MessageIds() }
    var message by remember { mutableStateOf<UiMessage?>(null) }
    MessageSnackbarEffect(
        message = message,
        snackbarHostState = snackbarHostState,
        onShown = { message = message.clearIfShown(it) },
        onAction = { _, id -> message = message.clearIfShown(id) }
    )
    fun report(opened: Boolean) {
        if (!opened) message = messages.create(uiText(Res.string.external_open_failed))
    }

    InfoPage(
        title = stringResource(Res.string.title_contact),
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState
    ) {
        noticeNo?.let { NoticeNumber(it) }
        InfoSection(
            stringResource(Res.string.contact_shelter_title),
            stringResource(Res.string.contact_shelter_body)
        ) {
            SoftButton(
                text = stringResource(Res.string.action_official_site),
                onClick = { report(ExternalActions.openUrl(OFFICIAL_SITE_URL)) }
            )
        }
        if (email.isNotBlank()) {
            MailSection(
                email = email,
                noticeNo = noticeNo,
                onResult = ::report,
                onCopied = { feedback ->
                    when (feedback) {
                        CopyFeedback.SHOWN_BY_SYSTEM -> Unit

                        CopyFeedback.NEEDS_APP_MESSAGE ->
                            message = messages.create(uiText(Res.string.contact_copied))

                        CopyFeedback.FAILED ->
                            message = messages.create(uiText(Res.string.copy_failed))
                    }
                }
            )
        }
    }
}

/** 어느 공고 이야기인지. 보호소에 전화할 때도 이 번호를 말하면 된다 — 고르고 복사할 수 있다. */
@Composable
private fun NoticeNumber(noticeNo: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        SelectionContainer(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(Res.string.contact_notice_no, noticeNo),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun MailSection(
    email: String,
    noticeNo: String?,
    onResult: (opened: Boolean) -> Unit,
    onCopied: (CopyFeedback) -> Unit,
) {
    val subject = noticeNo?.let { stringResource(Res.string.contact_mail_subject_notice, it) }
        ?: stringResource(Res.string.contact_mail_subject)
    val body = noticeNo?.let { stringResource(Res.string.contact_notice_no, it) + "\r\n\r\n" }
        .orEmpty()
    InfoSection(
        stringResource(Res.string.contact_service_title),
        stringResource(Res.string.contact_service_body)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectionContainer {
                Text(text = email, style = MaterialTheme.typography.titleMedium)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onResult(ExternalActions.mail(email, subject, body)) },
                    modifier = Modifier.outerFocusRing().heightIn(min = BottomBarButtonHeight)
                ) { Text(stringResource(Res.string.action_write_mail)) }
                SoftButton(
                    text = stringResource(Res.string.action_copy_mail),
                    onClick = { ExternalActions.copyText(email, onCopied) }
                )
            }
        }
    }
}

@Preview
@Composable
private fun ContactScreenPreview() {
    AnimalShelterTheme {
        ContactScreen(email = "help@example.com", noticeNo = "경남-사천-2026-00123", onBack = {})
    }
}
