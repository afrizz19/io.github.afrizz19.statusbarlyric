package io.github.afrizz19.statusbarlyric.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.afrizz19.statusbarlyric.R
import io.github.afrizz19.statusbarlyric.prefs.LyricPrefs
import kotlin.math.roundToInt

@Composable
fun AppearanceTab(
    style: LyricPrefs.Style,
    onChange: (LyricPrefs.Style) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GroupHeading(stringResource(R.string.section_colour_karaoke))
        SettingsGroup {
            Text(
                text = stringResource(R.string.lyric_colour),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(
                onClick = { onChange(style.copy(textColor = LyricPrefs.FOLLOW_CLOCK)) },
                enabled = style.textColor != LyricPrefs.FOLLOW_CLOCK,
            ) {
                Text(
                    stringResource(
                        if (style.textColor == LyricPrefs.FOLLOW_CLOCK) {
                            R.string.colour_following_clock
                        } else {
                            R.string.colour_follow_clock
                        },
                    ),
                )
            }
            ColorPickerSection(style.textColor, sentinel = LyricPrefs.FOLLOW_CLOCK) {
                onChange(style.copy(textColor = it))
            }
            Text(
                text = stringResource(R.string.colour_applies_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SettingsDivider()

            val wordMode = style.mode == LyricPrefs.MODE_WORD
            SwitchRow(
                title = stringResource(R.string.word_mode_title),
                subtitle = stringResource(R.string.word_mode_summary),
                checked = wordMode,
                onCheckedChange = {
                    onChange(style.copy(mode = if (it) LyricPrefs.MODE_WORD else LyricPrefs.MODE_LINE))
                },
            )

            if (wordMode) {
                Text(
                    text = stringResource(R.string.word_dim_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = { onChange(style.copy(wordDimColor = LyricPrefs.DERIVE_DIM)) },
                    enabled = style.wordDimColor != LyricPrefs.DERIVE_DIM,
                ) {
                    Text(
                        stringResource(
                            if (style.wordDimColor == LyricPrefs.DERIVE_DIM) {
                                R.string.word_dim_following
                            } else {
                                R.string.word_dim_follow
                            },
                        ),
                    )
                }

                if (style.wordDimColor == LyricPrefs.DERIVE_DIM) {
                    DpSliderRow(
                        label = stringResource(R.string.word_dim_amount),
                        value = style.wordDimAlpha,
                        from = 0.1f,
                        to = 0.9f,
                        steps = 15,
                        unitless = true,
                    ) {
                        onChange(style.copy(wordDimAlpha = it))
                    }
                } else {
                    ColorPickerSection(style.wordDimColor, sentinel = LyricPrefs.DERIVE_DIM) {
                        onChange(style.copy(wordDimColor = it))
                    }
                }

                SettingsDivider()

                SwitchRow(
                    title = stringResource(R.string.word_smooth_title),
                    subtitle = stringResource(R.string.word_smooth_summary),
                    checked = style.wordSmooth,
                    onCheckedChange = { onChange(style.copy(wordSmooth = it)) },
                )
            }
        }

        GroupHeading(stringResource(R.string.section_layout))
        SettingsGroup {
            val clampedPercent = LyricPrefs.clampMaxWidthPercent(style.maxWidthPercent)
            SliderHeader(
                title = stringResource(R.string.max_width_title),
                valueLabel = stringResource(R.string.max_width_value, clampedPercent),
                canReset = clampedPercent != LyricPrefs.DEF_MAX_WIDTH_PERCENT,
                onReset = { onChange(style.copy(maxWidthPercent = LyricPrefs.DEF_MAX_WIDTH_PERCENT)) },
            )
            Slider(
                value = clampedPercent.toFloat(),
                onValueChange = {
                    val snapped = ((it / 2f).roundToInt() * 2)
                        .coerceIn(LyricPrefs.MAX_WIDTH_PERCENT_MIN, LyricPrefs.MAX_WIDTH_PERCENT_MAX)
                    onChange(style.copy(maxWidthPercent = snapped))
                },
                valueRange = LyricPrefs.MAX_WIDTH_PERCENT_MIN.toFloat()..LyricPrefs.MAX_WIDTH_PERCENT_MAX.toFloat(),
                steps = ((LyricPrefs.MAX_WIDTH_PERCENT_MAX - LyricPrefs.MAX_WIDTH_PERCENT_MIN) / 2) - 1,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.max_width_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SettingsDivider()

            SwitchRow(
                title = stringResource(R.string.marquee_title),
                subtitle = stringResource(R.string.marquee_summary),
                checked = style.marquee,
                onCheckedChange = { onChange(style.copy(marquee = it)) },
            )
        }

        GroupHeading(stringResource(R.string.section_text_effects))
        SettingsGroup {
            SwitchRow(
                title = stringResource(R.string.shadow_title),
                subtitle = stringResource(R.string.shadow_summary),
                checked = style.shadowOn,
                onCheckedChange = { onChange(style.copy(shadowOn = it)) },
            )
            if (style.shadowOn) {
                ColorPickerSection(style.shadowColor, alphaAware = true) {
                    onChange(style.copy(shadowColor = it))
                }
                DpSliderRow(stringResource(R.string.shadow_blur), style.shadowRadiusDp, 0f, 8f, 15) {
                    onChange(style.copy(shadowRadiusDp = it))
                }
                DpSliderRow(stringResource(R.string.shadow_offset_x), style.shadowDxDp, -4f, 4f, 15) {
                    onChange(style.copy(shadowDxDp = it))
                }
                DpSliderRow(stringResource(R.string.shadow_offset_y), style.shadowDyDp, -4f, 4f, 15) {
                    onChange(style.copy(shadowDyDp = it))
                }
            }

            SettingsDivider()

            SwitchRow(
                title = stringResource(R.string.outline_title),
                subtitle = stringResource(R.string.outline_summary),
                checked = style.outlineOn,
                onCheckedChange = { onChange(style.copy(outlineOn = it)) },
            )
            if (style.outlineOn) {
                ColorPickerSection(style.outlineColor) {
                    onChange(style.copy(outlineColor = it))
                }
                DpSliderRow(stringResource(R.string.outline_thickness), style.outlineWidthDp, 0.25f, 3f, 10) {
                    onChange(style.copy(outlineWidthDp = it))
                }
                Text(
                    text = stringResource(R.string.outline_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
