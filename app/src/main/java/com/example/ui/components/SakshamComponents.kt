package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.data.local.CourseEntity
import com.example.data.local.LessonEntity
import com.example.data.preferences.AppPreferencesState

@Composable
fun LanguagePillBar(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { lang ->
            val selected = lang == current
            FilterChip(
                selected = selected,
                onClick = { onSelect(lang) },
                label = {
                    Text(
                        text = lang.nativeName,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("lang_chip_${lang.code}"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
fun FirebaseRequiredNoticeBanner(
    notice: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "AI setup notice",
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Text(
                text = notice,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun SampleDataBanner(
    label: String = "Demonstration Data — Clearly separated from verified production records",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = "Sample data indicator",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun ConnectivityOfflineBanner(
    isOnline: Boolean,
    offlineModeEnabled: Boolean,
    pendingSyncCount: Int,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isOnline || offlineModeEnabled || pendingSyncCount > 0) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = if (!isOnline || offlineModeEnabled) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (!isOnline || offlineModeEnabled) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                        contentDescription = "Connectivity status",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = if (!isOnline || offlineModeEnabled) "Offline Learning Mode Active"
                            else "Back Online",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = if (pendingSyncCount > 0) "$pendingSyncCount lesson updates queued to sync. AI Tutor needs internet + Firebase."
                            else "Downloaded courses work offline. AI Tutor requires internet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (pendingSyncCount > 0 && isOnline && !offlineModeEnabled) {
                    FilledTonalButton(
                        onClick = onSyncNow,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("sync_offline_button")
                    ) {
                        Text("Sync")
                    }
                }
            }
        }
    }
}

@Composable
fun ReadAloudButton(
    textToSpeak: String,
    language: AppLanguage,
    onSpeak: (String, AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Listen"
) {
    FilledTonalButton(
        onClick = { onSpeak(textToSpeak, language) },
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("read_aloud_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = "Listen aloud"
        )
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MetricTile(
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = contentColor)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun AccessibilitySheetDialog(
    prefs: AppPreferencesState,
    onFontScaleChange: (Float) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onLowBandwidthChange: (Boolean) -> Unit,
    onOfflineModeChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Language & Accessibility")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Preferred Language", style = MaterialTheme.typography.labelLarge)
                LanguagePillBar(current = prefs.language, onSelect = onLanguageChange)

                HorizontalDivider()

                Text("Text Size (${(prefs.fontScale * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1.0f to "Normal", 1.2f to "Large", 1.35f to "Extra").forEach { (scale, lbl) ->
                        FilterChip(
                            selected = kotlin.math.abs(prefs.fontScale - scale) < 0.05f,
                            onClick = { onFontScaleChange(scale) },
                            label = { Text(lbl) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("High Contrast Mode", style = MaterialTheme.typography.bodyLarge)
                        Text("Stronger colors for easier reading", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = prefs.highContrast, onCheckedChange = onHighContrastChange)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Low-Bandwidth Mode", style = MaterialTheme.typography.bodyLarge)
                        Text("Saves mobile data", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = prefs.lowBandwidthMode, onCheckedChange = onLowBandwidthChange)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Simulate Offline Mode", style = MaterialTheme.typography.bodyLarge)
                        Text("Test offline courses & sync queue", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = prefs.offlineModeEnabled, onCheckedChange = onOfflineModeChange)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
fun GradientMissionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

fun CourseEntity.localizedTitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.GUJARATI -> titleGu
    AppLanguage.HINDI -> titleHi
    AppLanguage.ENGLISH -> titleEn
}

fun CourseEntity.localizedDescription(lang: AppLanguage): String = when (lang) {
    AppLanguage.GUJARATI -> descriptionGu
    AppLanguage.HINDI -> descriptionHi
    AppLanguage.ENGLISH -> descriptionEn
}

fun LessonEntity.localizedTitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.GUJARATI -> titleGu
    AppLanguage.HINDI -> titleHi
    AppLanguage.ENGLISH -> titleEn
}

fun LessonEntity.localizedContent(lang: AppLanguage): String = when (lang) {
    AppLanguage.GUJARATI -> contentGu
    AppLanguage.HINDI -> contentHi
    AppLanguage.ENGLISH -> contentEn
}

fun LessonEntity.localizedAudioScript(lang: AppLanguage): String = when (lang) {
    AppLanguage.GUJARATI -> audioScriptGu
    AppLanguage.HINDI -> audioScriptHi
    AppLanguage.ENGLISH -> audioScriptEn
}
