package com.example.chronomate.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.chronomate.R
import com.example.chronomate.model.CalibrationEntry
import com.example.chronomate.model.ChronoData
import com.example.chronomate.model.ChronoType
import com.example.chronomate.model.CompensationMode
import com.example.chronomate.ui.components.FitPage
import com.example.chronomate.viewmodel.ChronoViewModel

@Composable
fun SettingsScreen(data: ChronoData, viewModel: ChronoViewModel) {
    val context = LocalContext.current
    var showEntries by remember { mutableStateOf(false) }

    FitPage(minHeight = 600.dp) {
        SettingSwitch(
            title = stringResource(R.string.dark_mode),
            description = stringResource(R.string.dark_mode_desc),
            checked = data.isDarkMode,
            onChange = { viewModel.toggleDarkMode(context, it) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        SettingSwitch(
            title = stringResource(R.string.keep_screen_on),
            description = stringResource(R.string.keep_screen_on_desc),
            checked = data.keepScreenOn,
            onChange = { viewModel.toggleKeepScreenOn(context, it) }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Chrono Selection
        var chronoExpanded by remember { mutableStateOf(false) }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.chrono_settings), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.select_chrono), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                OutlinedButton(onClick = { chronoExpanded = true }) {
                    Text(chronoName(data.chronoType))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = chronoExpanded, onDismissRequest = { chronoExpanded = false }) {
                    ChronoType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(chronoName(type)) },
                            onClick = {
                                viewModel.setChronoType(context, type)
                                chronoExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calibration Section
        Text(stringResource(R.string.calibration_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.calibration_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                var expandedMode by remember { mutableStateOf(false) }
                Text(stringResource(R.string.comp_mode_label), style = MaterialTheme.typography.labelMedium)
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    OutlinedButton(
                        onClick = { expandedMode = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(when(data.compensationMode) {
                            CompensationMode.NONE -> stringResource(R.string.comp_mode_none)
                            CompensationMode.MEDIAN -> stringResource(R.string.comp_mode_median)
                            CompensationMode.TRUST_EXTERNAL -> stringResource(R.string.comp_mode_external)
                        })
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = expandedMode, onDismissRequest = { expandedMode = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.comp_mode_none)) },
                            onClick = { viewModel.setCompensationMode(context, CompensationMode.NONE); expandedMode = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.comp_mode_median)) },
                            onClick = { viewModel.setCompensationMode(context, CompensationMode.MEDIAN); expandedMode = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.comp_mode_external)) },
                            onClick = { viewModel.setCompensationMode(context, CompensationMode.TRUST_EXTERNAL); expandedMode = false }
                        )
                    }
                }

                if (data.compensationMode != CompensationMode.NONE) {
                    Text(
                        text = stringResource(R.string.comp_factor_display).format(data.compensationFactor),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { if (data.isCalibrationActive) viewModel.stopCalibration() else viewModel.startCalibration() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (data.isCalibrationActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(if (data.isCalibrationActive) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (data.isCalibrationActive) stringResource(R.string.stop_calibration) else stringResource(R.string.start_calibration))
                    }
                    
                    OutlinedButton(
                        onClick = { viewModel.clearCalibration(context) },
                        modifier = Modifier.weight(0.6f),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(stringResource(R.string.clear_calibration))
                    }
                }

                if (data.calibrationEntries.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showEntries = true }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.calibration_entries, data.calibrationEntries.size), style = MaterialTheme.typography.titleSmall)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        val versionName = remember {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }
        Text("Chrono app v$versionName", modifier = Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.labelSmall)
    }

    if (showEntries && data.calibrationEntries.isNotEmpty()) {
        CalibrationEntriesDialog(
            entries = data.calibrationEntries,
            onUpdateControl = { index, value -> viewModel.updateCalibrationControlValue(context, index, value) },
            onDelete = { index -> viewModel.removeCalibrationEntry(context, index) },
            onClose = { showEntries = false }
        )
    }
}

@Composable
private fun chronoName(type: ChronoType): String = stringResource(
    when (type) {
        ChronoType.HT_X3000 -> R.string.ht_x3000
        ChronoType.HT_50 -> R.string.ht_50
    }
)

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** The list can be long, so it opens in its own window instead of stretching the page. */
@Composable
private fun CalibrationEntriesDialog(
    entries: List<CalibrationEntry>,
    onUpdateControl: (Int, Float?) -> Unit,
    onDelete: (Int) -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text("OK") } },
        title = { Text(stringResource(R.string.calibration_entries, entries.size)) },
        text = {
            Column {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Text(stringResource(R.string.chrono_val_header), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.control_val_header), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(48.dp))
                }
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(entries.indices.reversed().toList()) { index ->
                        CalibrationRow(
                            entry = entries[index],
                            onUpdateControl = { onUpdateControl(index, it) },
                            onDelete = { onDelete(index) }
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun CalibrationRow(
    entry: CalibrationEntry,
    onUpdateControl: (Float?) -> Unit,
    onDelete: () -> Unit
) {
    var textFieldValue by remember(entry.controlValue) { 
        mutableStateOf(TextFieldValue(
            text = entry.controlValue?.toString() ?: "",
            selection = TextRange(entry.controlValue?.toString()?.length ?: 0)
        )) 
    }
    
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "%.1f".format(entry.chronoValue),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        
        TextField(
            value = textFieldValue,
            onValueChange = {
                textFieldValue = it
                onUpdateControl(it.text.toFloatOrNull())
            },
            modifier = Modifier.weight(1f).height(48.dp),
            textStyle = MaterialTheme.typography.bodySmall,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
        
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Close, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
        }
    }
}
