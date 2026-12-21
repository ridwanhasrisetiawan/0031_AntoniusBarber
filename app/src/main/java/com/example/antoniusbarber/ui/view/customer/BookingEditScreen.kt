package com.example.antoniusbarber.ui.view.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.DatePickerField
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.TimePickerField
import com.example.antoniusbarber.viewmodel.BookingViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Customer mengubah jadwal booking yang masih berstatus menunggu. */
@Composable
fun BookingEditScreen(
    navController: NavHostController,
    bookingId: String,
    viewModel: BookingViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(bookingId) {
        viewModel.loadDetail(bookingId)
    }

    LaunchedEffect(state.selected) {
        val booking = state.selected

        if (booking != null && date.isBlank()) {
            date = booking.bookingDate
            time = booking.bookingTime.take(5)
            notes = booking.notes
        }
    }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.consumeSaved()
            navController.popBackStack()
        }
    }

    DetailScaffold(
        title = "Ubah Jadwal",
        onBack = { navController.popBackStack() },
    ) { padding ->
        val booking = state.selected

        when {
            booking == null && state.isLoading -> {
                LoadingBox(modifier = Modifier.padding(padding))
            }

            booking == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                ) {
                    ErrorText(message = state.message ?: "Booking tidak ditemukan")
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = booking.serviceName ?: "Layanan",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Barber: ${booking.barberName ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    DatePickerField(
                        label = "Tanggal",
                        value = date,
                        onValueChange = { date = it },
                    )

                    TimePickerField(
                        label = "Jam",
                        value = time,
                        onValueChange = { time = it },
                    )

                    AppTextField(
                        label = "Catatan (opsional)",
                        value = notes,
                        onValueChange = { notes = it },
                        singleLine = false,
                    )

                    ErrorText(message = formError ?: state.message)

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            formError = validateSchedule(date, time)

                            if (formError == null) {
                                viewModel.updateSchedule(
                                    bookingId = booking.id,
                                    date = date,
                                    time = if (time.length == 5) "$time:00" else time,
                                    notes = notes,
                                )
                            }
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (state.isSaving) "Menyimpan..." else "Simpan Perubahan")
                    }

                    Text(
                        text = "Jadwal hanya dapat diubah selama status booking masih menunggu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun validateSchedule(date: String, time: String): String? {
    if (date.isBlank()) return "Tanggal wajib dipilih"
    if (time.isBlank()) return "Jam wajib dipilih"

    val chosen = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
    } catch (error: Exception) {
        null
    } ?: return "Tanggal tidak valid"

    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    if (chosen.before(today.time)) return "Tanggal tidak boleh sudah lewat"

    return null
}
