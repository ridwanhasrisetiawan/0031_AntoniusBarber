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
import com.example.antoniusbarber.data.model.Barber
import com.example.antoniusbarber.data.model.BookingRequest
import com.example.antoniusbarber.data.model.Service
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.DatePickerField
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.DropdownPicker
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.TimePickerField
import com.example.antoniusbarber.ui.navigation.Routes
import com.example.antoniusbarber.util.formatRupiah
import com.example.antoniusbarber.viewmodel.BarberViewModel
import com.example.antoniusbarber.viewmodel.BookingViewModel
import com.example.antoniusbarber.viewmodel.ServiceViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun BookingFormScreen(
    navController: NavHostController,
    initialBarberId: String,
    initialServiceId: String,
    bookingViewModel: BookingViewModel = viewModel(),
    serviceViewModel: ServiceViewModel = viewModel(),
    barberViewModel: BarberViewModel = viewModel(),
) {
    val bookingState by bookingViewModel.state.collectAsState()
    val serviceState by serviceViewModel.state.collectAsState()
    val barberState by barberViewModel.state.collectAsState()

    var selectedService by remember { mutableStateOf<Service?>(null) }
    var selectedBarber by remember { mutableStateOf<Barber?>(null) }
    var date by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var time by remember { mutableStateOf("09:00") }
    var notes by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        serviceViewModel.load()
        barberViewModel.load()
    }

    // Menyesuaikan pilihan bila halaman dibuka dari detail barber.
    LaunchedEffect(serviceState.items, barberState.items) {
        if ((selectedBarber == null) && initialBarberId.isNotBlank()) {
            selectedBarber = barberState.items.firstOrNull { it.id == initialBarberId }
        }
        if ((selectedService == null) && initialServiceId.isNotBlank()) {
            selectedService = serviceState.items.firstOrNull { it.id == initialServiceId }
        }
    }

    LaunchedEffect(bookingState.saved) {
        if (bookingState.saved) {
            bookingViewModel.consumeSaved()
            navController.navigate(Routes.CUSTOMER_BOOKINGS) {
                popUpTo(Routes.CUSTOMER_HOME)
                launchSingleTop = true
            }
        }
    }

    DetailScaffold(
        title = "Form Booking",
        onBack = { navController.popBackStack() },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Layanan", style = MaterialTheme.typography.titleSmall)
            DropdownPicker(
                placeholder = "Pilih layanan",
                options = serviceState.items,
                selected = selectedService,
                labelOf = { "${it.name} • ${formatRupiah(it.price)}" },
                onSelect = { selectedService = it },
            )

            Text("Barber", style = MaterialTheme.typography.titleSmall)
            DropdownPicker(
                placeholder = "Pilih barber",
                options = barberState.items,
                selected = selectedBarber,
                labelOf = { "${it.name} • ${it.specialty}" },
                onSelect = { selectedBarber = it },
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

            ErrorText(message = formError ?: bookingState.message)

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    formError = validateBookingForm(selectedService, selectedBarber, date, time)

                    if (formError == null) {
                        bookingViewModel.create(
                            BookingRequest(
                                barberId = selectedBarber!!.id,
                                serviceId = selectedService!!.id,
                                bookingDate = date,
                                bookingTime = normalizeTime(time),
                                notes = notes,
                            ),
                        )
                    }
                },
                enabled = !bookingState.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (bookingState.isSaving) "Menyimpan..." else "Simpan Booking")
            }
        }
    }
}

private fun validateBookingForm(
    service: Service?,
    barber: Barber?,
    date: String,
    time: String,
): String? {
    if (service == null) return "Layanan wajib dipilih"
    if (barber == null) return "Barber wajib dipilih"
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

private fun normalizeTime(value: String): String = if (value.length == 5) "$value:00" else value
