package com.example.antoniusbarber.ui.view.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.antoniusbarber.ui.components.AppTextField
import com.example.antoniusbarber.ui.components.DetailScaffold
import com.example.antoniusbarber.ui.components.ErrorText
import com.example.antoniusbarber.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onRegistered: () -> Unit,
) {
    val message by viewModel.message.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    DetailScaffold(title = "Daftar Akun", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Buat akun pelanggan AntoniusBarber",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AppTextField("Nama lengkap", name, { name = it })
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
                label = "Password",
                value = password,
                onValueChange = { password = it },
                isPassword = true,
            )
            AppTextField(
                label = "Konfirmasi password",
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                isPassword = true,
            )

            ErrorText(message = message)

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    viewModel.clearMessage()
                    viewModel.register(
                        name = name,
                        email = email,
                        phone = phone,
                        password = password,
                        confirmPassword = confirmPassword,
                        onSuccess = onRegistered,
                    )
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Daftar")
            }
        }
    }
}
