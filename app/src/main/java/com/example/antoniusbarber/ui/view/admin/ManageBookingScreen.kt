package com.example.antoniusbarber.ui.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.antoniusbarber.data.model.Booking
import com.example.antoniusbarber.ui.components.ConfirmDialog
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.DropdownPicker
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.SearchField
import com.example.antoniusbarber.util.formatJam
import com.example.antoniusbarber.util.formatRupiah
import com.example.antoniusbarber.util.formatTanggal
import com.example.antoniusbarber.viewmodel.BookingUiState
import com.example.antoniusbarber.viewmodel.BookingViewModel

@Composable
fun ManageBookingScreen(
    navController: NavHostController,
    viewModel: BookingViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var deleting by remember { mutableStateOf<Booking?>(null) }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    DetailScaffold(
        title = "Kelola Booking",
        onBack = { navController.popBackStack() },
    ) { padding ->
        ManageBookingContent(
            padding = padding,
            state = state,
            onQueryChange = { viewModel.load(query = it) },
            onFilterStatus = { status -> viewModel.load(query = state.query, status = status) },
            onStatusChange = { booking, status -> viewModel.updateStatus(booking, status) },
        ) { deleting = it }
    }

    deleting?.let { target ->
        ConfirmDialog(
            title = "Hapus booking",
            message = "Hapus booking ${target.customerName ?: ""}? Data ulasan terkait juga terhapus.",
            onConfirm = {
                viewModel.delete(target)
                deleting = null
            },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ManageBookingContent(
    padding: PaddingValues,
    state: BookingUiState,
    onQueryChange: (String) -> Unit,
    onFilterStatus: (String?) -> Unit,
    onStatusChange: (Booking, String) -> Unit,
    onDelete: (Booking) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SearchField(
            query = state.query,
            onQueryChange = onQueryChange,
            placeholder = "Cari pelanggan atau barber",
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = state.statusFilter == null,
                onClick = { onFilterStatus(null) },
                label = { Text("Semua") },
            )

            FilterChip(
                selected = state.statusFilter == Booking.STATUS_MENUNGGU,
                onClick = { onFilterStatus(Booking.STATUS_MENUNGGU) },
                label = { Text("Menunggu") },
            )

            FilterChip(
                selected = state.statusFilter == Booking.STATUS_SELESAI,
                onClick = { onFilterStatus(Booking.STATUS_SELESAI) },
                label = { Text("Selesai") },
            )
        }

        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.items.isEmpty() -> EmptyBox("Belum ada booking")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { booking ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = booking.customerName ?: "Pelanggan",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = "${booking.serviceName ?: "-"} • ${booking.barberName ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "${formatTanggal(booking.bookingDate)} • ${formatJam(booking.bookingTime)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${formatRupiah(booking.servicePrice)} • ${booking.status}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }

                                IconButton(onClick = { onDelete(booking) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus")
                                }
                            }

                            Row(modifier = Modifier.padding(top = 8.dp)) {
                                DropdownPicker(
                                    placeholder = "Ubah status",
                                    options = Booking.ALL_STATUS,
                                    selected = null,
                                    labelOf = { it },
                                    onSelect = { onStatusChange(booking, it) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
