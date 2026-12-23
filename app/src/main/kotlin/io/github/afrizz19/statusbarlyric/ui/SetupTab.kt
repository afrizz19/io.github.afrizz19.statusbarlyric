package io.github.afrizz19.statusbarlyric.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.afrizz19.statusbarlyric.BuildConfig
import io.github.afrizz19.statusbarlyric.R
import io.github.afrizz19.statusbarlyric.prefs.LyricPrefs
import io.github.afrizz19.statusbarlyric.update.AppUpdateChecker
import io.github.afrizz19.statusbarlyric.update.UpdateOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val AUTHOR_NAME = "Afrizz19"
private const val AUTHOR_URL = "https://github.com/afrizz19"
private const val REPO_URL = "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric"
private const val KOFI_URL = "https://ko-fi.com/afrizz19"

@Composable
fun SetupTab(active: Boolean = LyricPrefs.sharedWithHook) {
    var showGuide by rememberSaveable { mutableStateOf(!active) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GroupHeading(stringResource(R.string.section_module_status))
        ModuleStatusCard(active = active)

        SettingsGroup {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.setup_instructions_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(onClick = { showGuide = !showGuide }) {
                    Text(
                        stringResource(if (showGuide) R.string.action_hide else R.string.action_show),
                    )
                }
            }

            if (showGuide) {
                SettingsDivider()
                GuideItem(
                    index = "1.",
                    title = stringResource(R.string.guide1_title),
                    body = stringResource(R.string.guide1_body),
                )
                GuideItem(
                    index = "2.",
                    title = stringResource(R.string.guide2_title),
                    body = stringResource(R.string.guide2_body),
                )
                GuideItem(
                    index = "3.",
                    title = stringResource(R.string.guide3_title),
                    body = stringResource(R.string.guide3_body),
                )
                Text(
                    text = stringResource(R.string.guide_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LanguageSection()

        GroupHeading(stringResource(R.string.section_updates))
        UpdatesSection()

        AppFooter()
    }
}

@Composable
private fun LanguageSection() {
    val context = LocalContext.current
    var current by remember { mutableStateOf(AppLocale.currentTag(context)) }

    GroupHeading(stringResource(R.string.section_language))
    SettingsGroup {
        Text(
            text = stringResource(R.string.language_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        AppLocale.options.forEach { (tag, labelRes) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .selectable(
                        selected = current == tag,
                        role = Role.RadioButton,
                        onClick = {
                            if (current != tag) {
                                AppLocale.setLanguage(context, tag)
                                current = tag
                                context.findActivity()?.recreate()
                            }
                        },
                    )
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = current == tag, onClick = null)
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun ModuleStatusCard(active: Boolean) {
    val container = if (active) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val content = if (active) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = container,
        contentColor = content,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(
                    if (active) R.string.status_active_title else R.string.status_inactive_title,
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(
                    if (active) R.string.status_active_body else R.string.status_inactive_body,
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun GuideItem(index: String, title: String, body: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = index,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdatesSection() {
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<UpdateOutcome?>(null) }

    fun runCheck() {
        if (checking) return
        checking = true
        scope.launch {
            outcome = withContext(Dispatchers.IO) { AppUpdateChecker.checkForUpdate() }
            checking = false
        }
    }

    LaunchedEffect(Unit) { runCheck() }

    SettingsGroup {
        Text(
            text = stringResource(
                R.string.updates_installed,
                BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE,
            ),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        if (checking) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
                Text(
                    text = stringResource(R.string.updates_checking),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            when (val current = outcome) {
                null -> Text(
                    text = stringResource(R.string.updates_idle_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                is UpdateOutcome.UpdateAvailable -> Text(
                    text = stringResource(R.string.updates_available, current.release.version),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                is UpdateOutcome.UpToDate -> Text(
                    text = stringResource(R.string.updates_uptodate, current.latestVersion),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                UpdateOutcome.NoReleases -> Text(
                    text = stringResource(R.string.updates_no_releases),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                is UpdateOutcome.Failed -> Text(
                    text = stringResource(R.string.updates_failed, current.reason),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val available = (outcome as? UpdateOutcome.UpdateAvailable)?.release
            if (available != null && !checking) {
                Button(
                    onClick = { runCatching { uriHandler.openUri(available.downloadUrl) } },
                ) {
                    Text(stringResource(R.string.action_download_version, available.version))
                }
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(available.releasePageUrl) } },
                ) {
                    Text(stringResource(R.string.action_release_notes))
                }
                TextButton(onClick = { runCheck() }) {
                    Text(stringResource(R.string.action_check_again))
                }
            } else {
                OutlinedButton(
                    onClick = { runCheck() },
                    enabled = !checking,
                ) {
                    Text(
                        stringResource(
                            when {
                                checking -> R.string.action_checking
                                outcome is UpdateOutcome.Failed -> R.string.action_retry_check
                                else -> R.string.action_check_updates
                            },
                        ),
                    )
                }
                TextButton(
                    onClick = {
                        runCatching { uriHandler.openUri(AppUpdateChecker.RELEASES_PAGE_URL) }
                    },
                ) {
                    Text(stringResource(R.string.action_github_releases))
                }
            }
        }
    }
}

@Composable
private fun AppFooter() {
    val uriHandler = LocalUriHandler.current
    Spacer(Modifier.height(4.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.footer_made_by, AUTHOR_NAME),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { runCatching { uriHandler.openUri(AUTHOR_URL) } }) {
                Text(stringResource(R.string.footer_github_profile))
            }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = { runCatching { uriHandler.openUri(REPO_URL) } }) {
                Text(stringResource(R.string.footer_source))
            }
        }
        FilledTonalButton(onClick = { runCatching { uriHandler.openUri(KOFI_URL) } }) {
            Text(stringResource(R.string.footer_kofi))
        }
        Text(
            text = stringResource(R.string.footer_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.footer_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(Modifier.height(8.dp))
}
