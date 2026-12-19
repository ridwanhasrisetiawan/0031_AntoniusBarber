package com.example.antoniusbarber.ui.view.profile

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.antoniusbarber.ServiceLocator
import com.example.antoniusbarber.data.model.ProfileRequest
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.CustomerScaffold
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.ui.navigation.Routes
import com.example.antoniusbarber.viewmodel.AccountViewModel

@Composable
fun ProfileScreen(
    navController: NavHostController,
    user: User?,
    onLogout: () -> Unit,
    viewModel: AccountViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf(user?.name.orEmpty()) }
    var phone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var photoName by remember { mutableStateOf(user?.photo) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(state.profile) {
        state.profile?.let {
            name = it.name
            phone = it.phone
            photoName = it.photo
        }
    }

    val pickPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            photoName = ServiceLocator.photoStorage.save(uri, "profil")
        }
    }

    CustomerScaffold(
        title = "Profil",
        currentRoute = Routes.PROFILE,
        navController = navController,
        actions = {
            TextButton(onClick = onLogout) {
                Text("Keluar")
            }
        },
    ) { padding ->
        ProfileContent(
            padding = padding,
            photoName = photoName,
            name = name,
            phone = phone,
            email = user?.email.orEmpty(),
            isSaving = state.isSaving,
            message = state.message,
            onNameChange = { name = it },
            onPhoneChange = { phone = it },
            onPickPhoto = { pickPhoto.launch("image/*") },
            onSave = {
                viewModel.updateProfile(
                    ProfileRequest(name = name, phone = phone, photo = photoName),
                )
            },
            onLogout = onLogout,
            context = context,
        )
    }
}

@Composable
private fun ProfileContent(
    padding: PaddingValues,
    photoName: String?,
    name: String,
    phone: String,
    email: String,
    isSaving: Boolean,
    message: String?,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onSave: () -> Unit,
    onLogout: () -> Unit,
    context: android.content.Context,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val file = ServiceLocator.photoStorage.file(photoName)
        val bitmap = file?.let { BitmapFactory.decodeFile(it.absolutePath) }

        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto profil",
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape),
            )
        } else {
            Text(
                text = "Foto profil belum dipilih",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        OutlinedButton(onClick = onPickPhoto) {
            Text("Pilih Foto")
        }

        AppTextField("Nama", name, onNameChange)
        AppTextField(
            label = "Nomor HP",
            value = phone,
            onValueChange = onPhoneChange,
            keyboardType = KeyboardType.Phone,
        )
        AppTextField("Email", email, {}, enabled = false)

        ErrorText(message = message)

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onSave,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (isSaving) "Menyimpan..." else "Simpan Perubahan")
        }

        TextButton(onClick = onLogout) {
            Text("Keluar dari akun")
        }

        if (file != null) {
            Text(
                text = "Disimpan di: ${file.parent}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = "Perangkat: ${context.packageName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
