package com.example.antoniusbarber.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Sapaan admin
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer,
                modifier = Modifier.size(52.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "A",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                    )
                }
            }

            Column {
                Text(
                    text = "Halo, ${userName ?: "Admin"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Kelola seluruh data barbershop",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // Kartu ringkasan
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(colors.primary, colors.tertiary))
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Panel Pengelolaan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary,
                    )
                    Text(
                        text = "Layanan, barber, booking, ulasan, dan pelanggan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimary.copy(alpha = 0.85f),
                    )
                }
            }
        }

        Text(
            text = "Menu",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AdminTile(
                icon = Icons.Default.ShoppingCart,
                title = "Layanan",
                subtitle = "Kelola layanan",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(Routes.ADMIN_SERVICES) },
            )

            AdminTile(
                icon = Icons.Default.Face,
                title = "Barber",
                subtitle = "Kelola barber",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(Routes.ADMIN_BARBERS) },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AdminTile(
                icon = Icons.Default.DateRange,
                title = "Booking",
                subtitle = "Ubah status booking",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(Routes.ADMIN_BOOKINGS) },
            )

            AdminTile(
                icon = Icons.Default.Star,
                title = "Ulasan",
                subtitle = "Pantau ulasan",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(Routes.ADMIN_REVIEWS) },
            )
        }

        AdminTile(
            icon = Icons.Default.Person,
            title = "Pelanggan",
            subtitle = "Tambah, ubah, dan hapus akun pelanggan",
            modifier = Modifier.fillMaxWidth(),
            onClick = { onNavigate(Routes.ADMIN_CUSTOMERS) },
        )
    }
}

@Composable
private fun AdminTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.secondaryContainer,
                modifier = Modifier.size(44.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
