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
import com.example.antoniusbarber.data.model.CustomerRequest
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.ConfirmDialog
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.EmptyBox
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.components.LoadingBox
import com.example.antoniusbarber.ui.components.SearchField
import com.example.antoniusbarber.viewmodel.AccountUiState
import com.example.antoniusbarber.viewmodel.AccountViewModel

@Composable
fun ManageCustomerScreen(
    navController: NavHostController,
    viewModel: AccountViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    var editing by remember { mutableStateOf<User?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadCustomers()
    }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.consumeSaved()
            showForm = false
            editing = null
        }
    }

    DetailScaffold(
        title = "Kelola Pelanggan",
        onBack = { navController.popBackStack() },
    ) { padding ->
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    editing = null
                    showForm = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah pelanggan")
                }
            },
        ) { inner ->
            ManageCustomerContent(
                padding = padding,
                innerPadding = inner,
                state = state,
                onQueryChange = { viewModel.loadCustomers(it) },
                onEdit = {
                    editing = it
                    showForm = true
                },
                onDelete = { deleting = it },
            )
        }
    }

    if (showForm) {
        CustomerFormDialog(
            initial = editing,
            isSaving = state.isSaving,
            message = state.message,
            onDismiss = {
                showForm = false
                viewModel.consumeMessage()
            },
            onSubmit = { request -> viewModel.saveCustomer(editing, request) },
        )
    }

    val target = deleting

    if (target != null) {
        ConfirmDialog(
            title = "Hapus pelanggan",
            message = "Hapus akun ${target.name}? Booking dan ulasannya ikut terhapus.",
            onConfirm = {
                viewModel.deleteCustomer(target)
                deleting = null
            },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ManageCustomerContent(
    padding: PaddingValues,
    innerPadding: PaddingValues,
    state: AccountUiState,
    onQueryChange: (String) -> Unit,
    onEdit: (User) -> Unit,
    onDelete: (User) -> Unit,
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
            placeholder = "Cari nama atau email",
        )

        ErrorText(message = state.message)

        when {
            state.isLoading -> LoadingBox()
            state.customers.isEmpty() -> EmptyBox("Belum ada pelanggan")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.customers) { customer ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(customer.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = customer.email,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = customer.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }

                            IconButton(onClick = { onEdit(customer) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah")
                            }

                            IconButton(onClick = { onDelete(customer) }) {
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
private fun CustomerFormDialog(
    initial: User?,
    isSaving: Boolean,
    message: String?,
    onDismiss: () -> Unit,
    onSubmit: (CustomerRequest) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Pelanggan" else "Ubah Pelanggan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField("Nama", name, { name = it })
                AppTextField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    keyboardType = KeyboardType.Email,
                )
                AppTextField(
                    label = "Nomor HP",
                    value = phone,
                    onValueChange = { phone = it },
                    keyboardType = KeyboardType.Phone,
                )
                AppTextField(
                    label = if (initial == null) "Password" else "Password baru (opsional)",
                    value = password,
                    onValueChange = { password = it },
                    isPassword = true,
                )
                ErrorText(message = error ?: message)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    error = when {
                        name.isBlank() -> "Nama wajib diisi"
                        !email.contains("@") -> "Format email tidak valid"
                        phone.isBlank() -> "Nomor HP wajib diisi"
                        initial == null && password.length < 8 -> "Password minimal 8 karakter"
                        initial != null && password.isNotBlank() && password.length < 8 ->
                            "Password minimal 8 karakter"

                        else -> null
                    }

                    if (error == null) {
                        onSubmit(
                            CustomerRequest(
                                name = name,
                                email = email,
                                phone = phone,
                                password = password.ifBlank { null },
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
