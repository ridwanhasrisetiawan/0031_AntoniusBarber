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
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.antoniusbarber.ServiceLocator
import com.example.antoniusbarber.data.model.Barber
import com.example.antoniusbarber.data.model.BarberRequest
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.BarberPhoto
import com.example.antoniusbarber.ui.components.ConfirmDialog
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.SearchField
import com.example.antoniusbarber.viewmodel.BarberUiState
import com.example.antoniusbarber.viewmodel.BarberViewModel

@Composable
fun ManageBarberScreen(
    navController: NavHostController,
    viewModel: BarberViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    var editing by remember { mutableStateOf<Barber?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Barber?>(null) }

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
        title = "Kelola Barber",
        onBack = { navController.popBackStack() },
    ) { padding ->
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    editing = null
                    showForm = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah barber")
                }
            },
        ) { inner ->
            ManageBarberContent(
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
        BarberFormDialog(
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
            title = "Hapus barber",
            message = "Hapus barber ${target.name}? Barber dengan booking aktif tidak dapat dihapus.",
            onConfirm = {
                viewModel.delete(target)
                deleting = null
            },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ManageBarberContent(
    padding: PaddingValues,
    innerPadding: PaddingValues,
    state: BarberUiState,
    onQueryChange: (String) -> Unit,
    onEdit: (Barber) -> Unit,
    onDelete: (Barber) -> Unit,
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
            placeholder = "Cari barber",
        )

        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.items.isEmpty() -> EmptyBox("Belum ada barber")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { barber ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            BarberPhoto(photoName = barber.photo, size = 48.dp)

                            Column(modifier = Modifier.weight(1f)) {
                                Text(barber.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${barber.specialty} • ${barber.experienceYears} tahun",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = barber.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }

                            IconButton(onClick = { onEdit(barber) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah")
                            }

                            IconButton(onClick = { onDelete(barber) }) {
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
private fun BarberFormDialog(
    initial: Barber?,
    isSaving: Boolean,
    message: String?,
    onDismiss: () -> Unit,
    onSubmit: (BarberRequest) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var specialty by remember { mutableStateOf(initial?.specialty.orEmpty()) }
    var experience by remember { mutableStateOf(initial?.experienceYears?.toString().orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var photo by remember { mutableStateOf(initial?.photo) }

    val pickPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            photo = ServiceLocator.photoStorage.save(uri, "barber") ?: photo
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Barber" else "Ubah Barber") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BarberPhoto(photoName = photo, size = 56.dp)

                    OutlinedButton(onClick = { pickPhoto.launch("image/*") }) {
                        Text(if (photo == null) "Pilih Foto" else "Ganti Foto")
                    }
                }

                AppTextField("Nama", name, { name = it })
                AppTextField("Spesialisasi", specialty, { specialty = it })
                AppTextField(
                    label = "Pengalaman (tahun)",
                    value = experience,
                    onValueChange = { experience = it },
                    keyboardType = KeyboardType.Number,
                )
                AppTextField(
                    label = "Nomor HP",
                    value = phone,
                    onValueChange = { phone = it },
                    keyboardType = KeyboardType.Phone,
                )
                ErrorText(message = error ?: message)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val years = experience.toIntOrNull()

                    error = when {
                        name.isBlank() -> "Nama wajib diisi"
                        specialty.isBlank() -> "Spesialisasi wajib diisi"
                        phone.isBlank() -> "Nomor HP wajib diisi"
                        years == null || years < 0 -> "Pengalaman harus angka"
                        else -> null
                    }

                    if (error == null) {
                        onSubmit(
                            BarberRequest(
                                name = name,
                                specialty = specialty,
                                experienceYears = years!!,
                                phone = phone,
                                photo = photo,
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
