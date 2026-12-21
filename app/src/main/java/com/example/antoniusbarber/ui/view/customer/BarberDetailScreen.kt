package com.example.antoniusbarber.ui.view.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.antoniusbarber.ui.components.BarberPhoto
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.navigation.Routes
import com.example.antoniusbarber.viewmodel.BarberViewModel

@Composable
fun BarberDetailScreen(
    navController: NavHostController,
    barberId: String,
    viewModel: BarberViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(barberId) {
        viewModel.loadDetail(barberId)
    }

    DetailScaffold(
        title = "Detail Barber",
        onBack = { navController.popBackStack() },
    ) { padding ->
        val barber = state.selected

        when {
            state.isLoading -> LoadingBox(modifier = Modifier.padding(padding))

            barber == null -> Column(modifier = Modifier.padding(padding).padding(20.dp)) {
                ErrorText(message = state.message ?: "Barber tidak ditemukan")
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BarberPhoto(photoName = barber.photo, size = 96.dp)

                Text(barber.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = barber.specialty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("Pengalaman ${barber.experienceYears} tahun")
                Text("No. HP ${barber.phone}")

                Row {
                    val rating = barber.averageRating ?: "-"
                    Text("Rating: ★ $rating")
                    Text(
                        text = "  •  ${barber.reviewCount ?: 0} ulasan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = { navController.navigate(Routes.bookingForm(barberId = barber.id)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Booking Barber Ini")
                }

                Text(
                    text = "Ulasan Pelanggan",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )

                val reviews = barber.reviews.orEmpty()

                if (reviews.isEmpty()) {
                    Text(
                        text = "Belum ada ulasan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    reviews.forEach { review ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row {
                                    Text(
                                        text = review.customerName ?: "Pelanggan",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "  ★ ${review.rating}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
