package com.example.antoniusbarber.ui.view.customer

import androidx.compose.foundation.clickable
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
import com.example.antoniusbarber.ui.components.CustomerScaffold
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.SearchField
import com.example.antoniusbarber.ui.navigation.Routes
import com.example.antoniusbarber.viewmodel.BarberUiState
import com.example.antoniusbarber.viewmodel.BarberViewModel

@Composable
fun BarberListScreen(
    navController: NavHostController,
    viewModel: BarberViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    CustomerScaffold(
        title = "Barber",
        currentRoute = Routes.CUSTOMER_BARBERS,
        navController = navController,
    ) { padding ->
        BarberContent(
            padding = padding,
            state = state,
            onQueryChange = { viewModel.load(it) },
            onSelect = { navController.navigate(Routes.barberDetail(it)) },
        )
    }
}

@Composable
private fun BarberContent(
    padding: PaddingValues,
    state: BarberUiState,
    onQueryChange: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SearchField(
            query = state.query,
            onQueryChange = onQueryChange,
            placeholder = "Cari barber",
        )

        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.items.isEmpty() -> EmptyBox("Belum ada barber")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { barber ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(barber.id) },
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            BarberPhoto(photoName = barber.photo, size = 48.dp)

                            Text(barber.name, style = MaterialTheme.typography.titleMedium)

                            Text(
                                text = barber.specialty,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(modifier = Modifier.padding(top = 6.dp)) {
                                Text(
                                    text = "${barber.experienceYears} tahun pengalaman",
                                    style = MaterialTheme.typography.bodySmall,
                                )

                                val rating = barber.averageRating
                                if (!rating.isNullOrBlank()) {
                                    Text(
                                        text = "  •  ★ $rating (${barber.reviewCount ?: 0})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
