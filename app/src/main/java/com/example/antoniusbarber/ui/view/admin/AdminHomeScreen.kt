package com.example.antoniusbarber.ui.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.ui.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    navController: NavHostController,
    user: User?,
    onLogout: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Admin") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Keluar")
                    }
                },
            )
        },
    ) { padding ->
        AdminHomeContent(
            padding = padding,
            userName = user?.name,
            onNavigate = { navController.navigate(it) },
        )
    }
}

@Composable
private fun AdminHomeContent(
    padding: PaddingValues,
    userName: String?,
    onNavigate: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Halo, ${userName ?: "Admin"}",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Kelola seluruh data barbershop dari sini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        AdminMenuCard("Kelola Layanan", "Tambah, ubah, hapus layanan") {
            onNavigate(Routes.ADMIN_SERVICES)
        }
        AdminMenuCard("Kelola Barber", "Tambah, ubah, hapus data barber") {
            onNavigate(Routes.ADMIN_BARBERS)
        }
        AdminMenuCard("Kelola Booking", "Ubah status dan hapus booking") {
            onNavigate(Routes.ADMIN_BOOKINGS)
        }
        AdminMenuCard("Kelola Ulasan", "Pantau dan hapus ulasan pelanggan") {
            onNavigate(Routes.ADMIN_REVIEWS)
        }
        AdminMenuCard("Kelola Pelanggan", "Tambah, ubah, hapus akun pelanggan") {
            onNavigate(Routes.ADMIN_CUSTOMERS)
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text("Buka")
            }
        }
    }
}
