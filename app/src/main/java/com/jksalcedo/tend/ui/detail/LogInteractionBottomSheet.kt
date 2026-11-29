package com.jksalcedo.tend.ui.detail
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.jksalcedo.tend.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import com.jksalcedo.tend.domain.model.InteractionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogInteractionBottomSheet(
    onDismissRequest: () -> Unit,
    onLogInteraction: (LocalDate, Set<InteractionType>, String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = LocalDate.now()
    var selectedEpochDay by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    val selectedDate = LocalDate.ofEpochDay(selectedEpochDay)
    var selectedMask by rememberSaveable { mutableStateOf(0) }
    var noteText by rememberSaveable { mutableStateOf("") }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(LocalLocale.current.platformLocale)

    if (showDatePicker) {
        // Material date picker uses UTC midnight, not the device's local midnight.
        val maxDate = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli(),
            selectableDates = remember(maxDate) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= maxDate
                    override fun isSelectableYear(year: Int) = year <= today.year
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis?.let { it <= maxDate } == true,
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            selectedEpochDay = Instant.ofEpochMilli(it).atOffset(ZoneOffset.UTC)
                                .toLocalDate().toEpochDay()
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        ) { DatePicker(state = pickerState) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.person_detail_log_interaction),
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Interaction date", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (selectedDate == today) "Today · ${selectedDate.format(formatter)}"
                    else selectedDate.format(formatter))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "How did you connect? Select all that apply.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InteractionType.entries.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { type ->
                            val bit = 1 shl type.ordinal
                            val isSelected = selectedMask and bit != 0
                            FilterChip(
                                modifier = Modifier.weight(1f)
                                    .height(48.dp),
                                selected = isSelected,
                                onClick = { selectedMask = selectedMask xor bit },
                                label = {
                                    Text(
                                        text = type.displayName,
                                        maxLines = 1
                                    )
                                },
                                leadingIcon = {
                                    val icon = getInteractionIcon(type)
                                    Icon(imageVector = icon, contentDescription = type.displayName)
                                }
                            )
                        }
                        if (rowItems.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Interaction Notes (Optional)") },
                placeholder = { Text("e.g. Discussed weekend plans, had coffee") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onDismissRequest) {
                    Text(stringResource(R.string.common_cancel))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    enabled = !selectedDate.isAfter(today),
                    onClick = {
                        val types = InteractionType.entries.filter {
                            selectedMask and (1 shl it.ordinal) != 0
                        }.toSet()
                        onLogInteraction(selectedDate, types, noteText.ifBlank { null })
                        onDismissRequest()
                    }
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Log")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

fun getInteractionIcon(type: InteractionType): ImageVector {
    return when (type) {
        InteractionType.CALL -> Icons.Default.Phone
        InteractionType.MESSAGE -> Icons.AutoMirrored.Filled.Send
        InteractionType.MEETUP -> Icons.Default.Face
        InteractionType.VIDEO_CALL -> Icons.Default.Videocam
        InteractionType.OTHER -> Icons.Default.Edit
    }
}
