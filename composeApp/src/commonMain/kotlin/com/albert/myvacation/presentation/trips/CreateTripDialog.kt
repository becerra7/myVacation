package com.albert.myvacation.presentation.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.albert.myvacation.presentation.components.AppTextField
import com.albert.myvacation.presentation.components.PrimaryButton
import com.albert.myvacation.theme.LocalSpacing
import kotlinx.datetime.LocalDate

/** Create-trip form. Dates are optional ISO (yyyy-MM-dd); a date picker is a
 *  later polish (kept text-based to keep the first slice small). */
@Composable
fun CreateTripDialog(
    creating: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, destination: String, start: LocalDate?, end: LocalDate?) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("") }
    var end by remember { mutableStateOf("") }
    val spacing = LocalSpacing.current

    fun parse(s: String): LocalDate? = s.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New trip") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppTextField(value = name, onValueChange = { name = it }, label = "Name (e.g. Colombia 2026)")
                AppTextField(value = destination, onValueChange = { destination = it }, label = "Destination")
                AppTextField(value = start, onValueChange = { start = it }, label = "Start date (YYYY-MM-DD, optional)")
                AppTextField(value = end, onValueChange = { end = it }, label = "End date (YYYY-MM-DD, optional)")
                Text(
                    "Tip: once created, you can sync the itinerary to Google Calendar.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Create",
                onClick = { onCreate(name, destination, parse(start), parse(end)) },
                enabled = name.isNotBlank() && destination.isNotBlank(),
                loading = creating,
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
