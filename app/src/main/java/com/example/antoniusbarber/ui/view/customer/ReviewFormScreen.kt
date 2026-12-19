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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.antoniusbarber.data.model.ReviewRequest
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.viewmodel.ReviewViewModel

@Composable
fun ReviewFormScreen(
    navController: NavHostController,
    bookingId: String,
    barberId: String,
    viewModel: ReviewViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.consumeSaved()
            navController.popBackStack()
        }
    }

    DetailScaffold(
        title = "Beri Ulasan",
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
            Text("Rating", style = MaterialTheme.typography.titleSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { value ->
                    FilterChip(
                        selected = rating == value,
                        onClick = { rating = value },
                        label = { Text(value.toString()) },
                    )
                }
            }

            AppTextField(
                label = "Komentar (maksimal 300 karakter)",
                value = comment,
                onValueChange = {
                    if (it.length <= 300) comment = it
                },
                singleLine = false,
            )

            Text(
                text = "${comment.length}/300",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            ErrorText(message = formError ?: state.message)

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    formError = if (comment.isBlank()) {
                        "Komentar wajib diisi"
                    } else {
                        null
                    }

                    if (formError == null) {
                        viewModel.save(
                            null,
                            ReviewRequest(bookingId = bookingId, rating = rating, comment = comment),
                        )
                    }
                },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.isSaving) "Mengirim..." else "Kirim Ulasan")
            }

            Text(
                text = "Barber ID: $barberId",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
