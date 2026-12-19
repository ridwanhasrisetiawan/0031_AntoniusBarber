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
import com.example.antoniusbarber.data.model.Review
import com.example.antoniusbarber.ui.components.ConfirmDialog
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.SearchField
import com.example.antoniusbarber.viewmodel.ReviewUiState
import com.example.antoniusbarber.viewmodel.ReviewViewModel

@Composable
fun ManageReviewScreen(
    navController: NavHostController,
    viewModel: ReviewViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var deleting by remember { mutableStateOf<Review?>(null) }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    DetailScaffold(
        title = "Kelola Ulasan",
        onBack = { navController.popBackStack() },
    ) { padding ->
        ManageReviewContent(
            padding = padding,
            state = state,
            onQueryChange = { viewModel.load(it) },
            onDelete = { deleting = it },
        )
    }

    val target = deleting

    if (target != null) {
        ConfirmDialog(
            title = "Hapus ulasan",
            message = "Hapus ulasan dari ${target.customerName ?: "pelanggan"}?",
            onConfirm = {
                viewModel.delete(target)
                deleting = null
            },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ManageReviewContent(
    padding: PaddingValues,
    state: ReviewUiState,
    onQueryChange: (String) -> Unit,
    onDelete: (Review) -> Unit,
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
            placeholder = "Cari barber atau komentar",
        )

        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.items.isEmpty() -> EmptyBox("Belum ada ulasan")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { review ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${review.customerName ?: "Pelanggan"} → ${review.barberName ?: "Barber"}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Rating: ★ ${review.rating}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }

                            IconButton(onClick = { onDelete(review) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}
