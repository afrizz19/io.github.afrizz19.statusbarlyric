package io.github.afrizz19.statusbarlyric.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.afrizz19.statusbarlyric.R
import io.github.afrizz19.statusbarlyric.prefs.LyricPrefs
import kotlin.math.roundToInt

@Composable
fun PlaybackTab(
    style: LyricPrefs.Style,
    onChange: (LyricPrefs.Style) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GroupHeading(stringResource(R.string.section_timing))
        SettingsGroup {
            val offsetSuffix = when {
                style.syncOffsetMs > 0 -> stringResource(R.string.sync_offset_earlier)
                style.syncOffsetMs < 0 -> stringResource(R.string.sync_offset_later)
                else -> ""
            }
            val offsetLabel = "${if (style.syncOffsetMs > 0) "+" else ""}${style.syncOffsetMs} ms" +
                offsetSuffix
            SliderHeader(
                title = stringResource(R.string.sync_offset_title),
                valueLabel = offsetLabel,
                canReset = style.syncOffsetMs != LyricPrefs.DEF_SYNC_OFFSET,
                onReset = { onChange(style.copy(syncOffsetMs = LyricPrefs.DEF_SYNC_OFFSET)) },
            )
            Slider(
                value = style.syncOffsetMs.toFloat(),
                onValueChange = {
                    val snapped = ((it / 50f).roundToInt() * 50)
                        .coerceIn(LyricPrefs.SYNC_OFFSET_MIN, LyricPrefs.SYNC_OFFSET_MAX)
                    onChange(style.copy(syncOffsetMs = snapped))
                },
                valueRange = LyricPrefs.SYNC_OFFSET_MIN.toFloat()..LyricPrefs.SYNC_OFFSET_MAX.toFloat(),
                steps = 59,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.sync_offset_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        GroupHeading(stringResource(R.string.section_media_lock))
        SettingsGroup {
            SwitchRow(
                title = stringResource(R.string.ignore_video_title),
                subtitle = stringResource(R.string.ignore_video_summary),
                checked = style.ignoreVideoApps,
                onCheckedChange = { onChange(style.copy(ignoreVideoApps = it)) },
            )
            OutlinedTextField(
                value = style.blockedPackagesRaw,
                onValueChange = { onChange(style.copy(blockedPackagesRaw = it)) },
                label = { Text(stringResource(R.string.blocked_packages_label)) },
                placeholder = { Text("com.example.video, org.example.radio") },
                supportingText = {
                    Text(stringResource(R.string.blocked_packages_hint))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            SettingsDivider()

            SwitchRow(
                title = stringResource(R.string.hide_lockscreen_title),
                subtitle = stringResource(R.string.hide_lockscreen_summary),
                checked = style.hideOnLockScreen,
                onCheckedChange = { onChange(style.copy(hideOnLockScreen = it)) },
            )
        }

        GroupHeading(stringResource(R.string.section_experimental))
        SettingsGroup {
            SwitchRow(
                title = stringResource(R.string.aod_title),
                subtitle = stringResource(R.string.aod_summary),
                checked = style.aodEnabled,
                onCheckedChange = { onChange(style.copy(aodEnabled = it)) },
            )
            if (style.aodEnabled) {
                SettingsDivider()
                SwitchRow(
                    title = stringResource(R.string.aod_word_title),
                    subtitle = stringResource(R.string.aod_word_summary),
                    checked = style.aodWord,
                    onCheckedChange = { onChange(style.copy(aodWord = it)) },
                )
                SettingsDivider()
                SliderHeader(
                    title = stringResource(R.string.aod_position_title),
                    valueLabel = stringResource(R.string.aod_position_value, style.aodPositionPercent),
                    canReset = style.aodPositionPercent != LyricPrefs.DEF_AOD_POSITION_PERCENT,
                    onReset = {
                        onChange(style.copy(aodPositionPercent = LyricPrefs.DEF_AOD_POSITION_PERCENT))
                    },
                )
                Slider(
                    value = style.aodPositionPercent.toFloat(),
                    onValueChange = {
                        onChange(style.copy(aodPositionPercent = LyricPrefs.clampAodPositionPercent(it.roundToInt())))
                    },
                    valueRange = LyricPrefs.AOD_POSITION_PERCENT_MIN.toFloat()..
                        LyricPrefs.AOD_POSITION_PERCENT_MAX.toFloat(),
                    steps = LyricPrefs.AOD_POSITION_PERCENT_MAX - LyricPrefs.AOD_POSITION_PERCENT_MIN - 1,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.aod_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SettingsDivider()

            SwitchRow(
                title = stringResource(R.string.landscape_title),
                subtitle = stringResource(R.string.landscape_summary),
                checked = style.landscapeOverlay,
                onCheckedChange = { onChange(style.copy(landscapeOverlay = it)) },
            )
            if (style.landscapeOverlay) {
                SettingsDivider()
                SwitchRow(
                    title = stringResource(R.string.landscape_word_title),
                    subtitle = stringResource(R.string.landscape_word_summary),
                    checked = style.landscapeWord,
                    onCheckedChange = { onChange(style.copy(landscapeWord = it)) },
                )
            }
        }
    }
}
