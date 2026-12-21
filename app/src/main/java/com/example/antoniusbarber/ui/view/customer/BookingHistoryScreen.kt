package com.example.antoniusbarber.ui.view.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.antoniusbarber.data.model.Review
import com.example.antoniusbarber.ui.components.ConfirmDialog
import com.example.antoniusbarber.ui.components.CustomerScaffold
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.navigation.Routes
import com.example.antoniusbarber.util.formatJam
import com.example.antoniusbarber.util.formatRupiah
import com.example.antoniusbarber.util.formatTanggal
import com.example.antoniusbarber.viewmodel.BookingUiState
import com.example.antoniusbarber.viewmodel.BookingViewModel
import com.example.antoniusbarber.viewmodel.ReviewViewModel

@Composable
fun BookingHistoryScreen(
    navController: NavHostController,
    viewModel: BookingViewModel = viewModel(),
    reviewViewModel: ReviewViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val reviewState by reviewViewModel.state.collectAsState()
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    LaunchedEffect(Unit) {
        viewModel.load()
        reviewViewModel.load()
    }

    CustomerScaffold(
        title = "Riwayat Booking",
        currentRoute = Routes.CUSTOMER_BOOKINGS,
        navController = navController,
    ) { padding ->
        BookingHistoryContent(
            padding = padding,
            state = state,
            reviews = reviewState.items,
            onCancel = { bookingToCancel = it },
            onEdit = { navController.navigate(Routes.bookingEdit(it.id)) },
            onReview = { booking, reviewId ->
                navController.navigate(
                    Routes.reviewForm(booking.id, booking.barberId, reviewId),
                )
            },
        )
    }

    val target = bookingToCancel

    if (target != null) {
        ConfirmDialog(
            title = "Batalkan booking",
            message = "Yakin ingin membatalkan booking untuk ${target.serviceName ?: "layanan"}?",
            confirmLabel = "Batalkan",
            onConfirm = {
                viewModel.delete(target)
                bookingToCancel = null
            },
            onDismiss = { bookingToCancel = null },
        )
    }
}

@Composable
private fun BookingHistoryContent(
    padding: PaddingValues,
    state: BookingUiState,
    reviews: List<Review>,
    onCancel: (Booking) -> Unit,
    onEdit: (Booking) -> Unit,
    onReview: (Booking, String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp),
    ) {
        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.items.isEmpty() -> EmptyBox("Belum ada booking")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { booking ->
                    val review = reviews.firstOrNull { it.bookingId == booking.id }

                    BookingCard(
                        booking = booking,
                        reviewId = review?.id,
                        onCancel = { onCancel(booking) },
                        onEdit = { onEdit(booking) },
                        onReview = { onReview(booking, review?.id.orEmpty()) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    reviewId: String?,
    onCancel: () -> Unit,
    onEdit: () -> Unit,
    onReview: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = booking.serviceName ?: "Layanan",
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = "Barber: ${booking.barberName ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
            )

            Text(
                text = "${formatTanggal(booking.bookingDate)} • ${formatJam(booking.bookingTime)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = formatRupiah(booking.servicePrice),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 4.dp),
            )

            Text(
                text = "Status: ${booking.status}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )

            if (booking.notes.isNotBlank()) {
                Text(
                    text = "Catatan: ${booking.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (booking.status == Booking.STATUS_MENUNGGU) {
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = onEdit) {
                        Text("Ubah Jadwal")
                    }

                    OutlinedButton(onClick = onCancel) {
                        Text("Batalkan")
                    }
                }
            }

            if (booking.status == Booking.STATUS_SELESAI) {
                Row(modifier = Modifier.padding(top = 10.dp)) {
                    OutlinedButton(onClick = onReview) {
                        Text(if (reviewId == null) "Beri Ulasan" else "Ubah Ulasan")
                    }
                }
            }
        }
    }
}
