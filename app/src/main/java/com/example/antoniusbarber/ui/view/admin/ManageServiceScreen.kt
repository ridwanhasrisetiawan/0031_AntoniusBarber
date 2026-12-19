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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.antoniusbarber.data.model.Service
import com.example.antoniusbarber.data.model.ServiceRequest
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.ConfirmDialog
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.SearchField
import com.example.antoniusbarber.util.formatRupiah
import com.example.antoniusbarber.viewmodel.ServiceUiState
import com.example.antoniusbarber.viewmodel.ServiceViewModel

@Composable
fun ManageServiceScreen(
    navController: NavHostController,
    viewModel: ServiceViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    var editing by remember { mutableStateOf<Service?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Service?>(null) }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.consumeSaved()
            showForm = false
            editing = null
        }
    }

    DetailScaffold(
        title = "Kelola Layanan",
        onBack = { navController.popBackStack() },
    ) { padding ->
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    editing = null
                    showForm = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah layanan")
                }
            },
        ) { inner ->
            ManageServiceContent(
                padding = padding,
                innerPadding = inner,
                state = state,
                onQueryChange = { viewModel.load(it) },
                onEdit = {
                    editing = it
                    showForm = true
                },
                onDelete = { deleting = it },
            )
        }
    }

    if (showForm) {
        ServiceFormDialog(
            initial = editing,
            isSaving = state.isSaving,
            message = state.message,
            onDismiss = {
                showForm = false
                viewModel.consumeMessage()
            },
            onSubmit = { request -> viewModel.save(editing, request) },
        )
    }

    val target = deleting

    if (target != null) {
        ConfirmDialog(
            title = "Hapus layanan",
            message = "Hapus layanan ${target.name}? Tindakan ini tidak dapat dibatalkan.",
            onConfirm = {
                viewModel.delete(target)
                deleting = null
            },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ManageServiceContent(
    padding: PaddingValues,
    innerPadding: PaddingValues,
    state: ServiceUiState,
    onQueryChange: (String) -> Unit,
    onEdit: (Service) -> Unit,
    onDelete: (Service) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(innerPadding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SearchField(
            query = state.query,
            onQueryChange = onQueryChange,
            placeholder = "Cari layanan",
        )

        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.items.isEmpty() -> EmptyBox("Belum ada layanan")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { service ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(service.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${service.category} • ${formatRupiah(service.price)} • ${service.durationMinutes} menit",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }

                            IconButton(onClick = { onEdit(service) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah")
                            }

                            IconButton(onClick = { onDelete(service) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceFormDialog(
    initial: Service?,
    isSaving: Boolean,
    message: String?,
    onDismiss: () -> Unit,
    onSubmit: (ServiceRequest) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var price by remember { mutableStateOf(initial?.price.orEmpty()) }
    var duration by remember { mutableStateOf(initial?.durationMinutes?.toString().orEmpty()) }
    var category by remember { mutableStateOf(initial?.category.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Layanan" else "Ubah Layanan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField("Nama", name, { name = it })
                AppTextField("Deskripsi", description, { description = it }, singleLine = false)
                AppTextField(
                    label = "Harga",
                    value = price,
                    onValueChange = { price = it },
                    keyboardType = KeyboardType.Number,
                )
                AppTextField(
                    label = "Durasi (menit)",
                    value = duration,
                    onValueChange = { duration = it },
                    keyboardType = KeyboardType.Number,
                )
                AppTextField("Kategori", category, { category = it })
                ErrorText(message = error ?: message)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceValue = price.toDoubleOrNull()
                    val durationValue = duration.toIntOrNull()

                    error = when {
                        name.isBlank() -> "Nama wajib diisi"
                        category.isBlank() -> "Kategori wajib diisi"
                        priceValue == null || priceValue <= 0.0 -> "Harga harus angka positif"
                        durationValue == null || durationValue <= 0 -> "Durasi harus angka positif"
                        else -> null
                    }

                    if (error == null) {
                        onSubmit(
                            ServiceRequest(
                                name = name,
                                description = description,
                                price = priceValue!!,
                                durationMinutes = durationValue!!,
                                category = category,
                            )
                        )
                    }
                },
                enabled = !isSaving,
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
