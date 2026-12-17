package com.booker.feature.reader.common

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.booker.R
import com.booker.domain.model.Bookmark
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.reader_theme_system
    ThemeMode.LIGHT -> R.string.reader_theme_light
    ThemeMode.DARK -> R.string.reader_theme_dark
    ThemeMode.SEPIA -> R.string.reader_theme_sepia
}

/** Theme picker, plus font size and line spacing when [showTextOptions] is true (EPUB only). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    preferences: ReadingPreferences,
    showTextOptions: Boolean,
    onPreferencesChange: (ReadingPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.reader_settings_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )

            Text(text = stringResource(R.string.reader_theme_label), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.theme == mode,
                        onClick = { onPreferencesChange(preferences.copy(theme = mode)) },
                        label = { Text(text = stringResource(mode.labelRes())) },
                    )
                }
            }

            if (showTextOptions) {
                LabeledSlider(
                    label = stringResource(R.string.reader_font_size),
                    valueText = "${preferences.fontSizeSp}",
                    value = preferences.fontSizeSp.toFloat(),
                    valueRange = FONT_SIZE_RANGE_START..FONT_SIZE_RANGE_END,
                    steps = (FONT_SIZE_RANGE_END - FONT_SIZE_RANGE_START).toInt() - 1,
                    onValueChange = { onPreferencesChange(preferences.copy(fontSizeSp = it.toInt())) },
                )
                LabeledSlider(
                    label = stringResource(R.string.reader_line_spacing),
                    valueText = String.format(Locale.US, "%.1f", preferences.lineSpacing),
                    value = preferences.lineSpacing,
                    valueRange = LINE_SPACING_RANGE_START..LINE_SPACING_RANGE_END,
                    steps = LINE_SPACING_STEPS,
                    onValueChange = { onPreferencesChange(preferences.copy(lineSpacing = Math.round(it * 10) / 10f)) },
                )
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.titleMedium)
            Text(text = valueText, style = MaterialTheme.typography.bodyLarge)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
        )
    }
}

/** The bookmarks of one book. Tap one to jump there; the bin removes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksSheet(
    bookmarks: List<Bookmark>,
    labelFor: @Composable (Bookmark) -> String,
    onOpen: (Bookmark) -> Unit,
    onDelete: (Bookmark) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
        ) {
            Text(
                text = stringResource(R.string.bookmarks_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .semantics { heading() },
            )
            if (bookmarks.isEmpty()) {
                Text(
                    text = stringResource(R.string.bookmarks_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            } else {
                LazyColumn {
                    items(bookmarks, key = { it.id }) { bookmark ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpen(bookmark) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = labelFor(bookmark), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = DateFormat.getDateInstance(DateFormat.MEDIUM)
                                        .format(Date(bookmark.createdAtMillis)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onDelete(bookmark) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.bookmark_delete),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val FONT_SIZE_RANGE_START = 12f
private const val FONT_SIZE_RANGE_END = 32f
private const val LINE_SPACING_RANGE_START = 1.2f
private const val LINE_SPACING_RANGE_END = 2.4f
private const val LINE_SPACING_STEPS = 11 // 1.2, 1.3 ... 2.4
