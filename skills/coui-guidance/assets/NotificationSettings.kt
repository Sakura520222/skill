package example.coui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.preference.SwitchPreference

@Composable
fun NotificationSettings(
    title: String,
    groupTitle: String,
    switchTitle: String,
    infoTitle: String,
    infoMessage: String,
    closeLabel: String,
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = COUIScrollBehavior()

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { TopAppBar(title = title, scrollBehavior = scrollBehavior) },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .consumeWindowInsets(insets)
                .verticalScroll(rememberScrollState()),
        ) {
            PreferenceCategory(title = groupTitle)
            Card(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                CardListGroup {
                    item {
                        SwitchPreference(
                            checked = notificationsEnabled,
                            onCheckedChange = onNotificationsChange,
                            title = switchTitle,
                        )
                    }
                    item {
                        BasicComponent(title = infoTitle, onClick = { showInfo = true })
                    }
                }
            }
        }

        OverlayDialog(
            show = showInfo,
            title = infoTitle,
            summary = infoMessage,
            onDismissRequest = { showInfo = false },
        ) {
            DialogButtonBar(
                negative = null,
                positive = DialogButtonBarAction(text = closeLabel) { showInfo = false },
            )
        }
    }
}
