package com.example.antoniusbarber.ui.view.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.ui.components.CustomerScaffold
import com.example.antoniusbarber.ui.navigation.Routes

@Composable
fun CustomerHomeScreen(
    navController: NavHostController,
    user: User?,
) {
    CustomerScaffold(
        title = "AntoniusBarber",
        currentRoute = Routes.CUSTOMER_HOME,
        navController = navController,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Halo, ${user?.name ?: "Pelanggan"}",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Pesan jadwal cukur tanpa harus antre di tempat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { navController.navigate(Routes.bookingForm()) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Buat Booking")
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Lihat Layanan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Daftar layanan beserta harga dan durasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { navController.navigate(Routes.CUSTOMER_SERVICES) }) {
                        Text("Buka Layanan")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pilih Barber", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Lihat profil, pengalaman, dan ulasan barber.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { navController.navigate(Routes.CUSTOMER_BARBERS) }) {
                        Text("Buka Barber")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Riwayat Booking", style = MaterialTheme.typography.titleMedium)
                    Row {
                        Text(
                            text = "Pantau status booking dan beri ulasan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { navController.navigate(Routes.CUSTOMER_BOOKINGS) }) {
                        Text("Buka Riwayat")
                    }
                }
            }
        }
    }
}
