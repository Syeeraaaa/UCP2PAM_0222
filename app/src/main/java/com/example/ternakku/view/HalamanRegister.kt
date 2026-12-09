package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.ternakku.R
import com.example.ternakku.uicontroller.viewmodel.RegisterViewModel

@Composable
fun HalamanRegister(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Username, email & password diambil langsung dari ViewModel.

    LaunchedEffect(viewModel.registerSuccess) {
        if (viewModel.registerSuccess) onRegisterSuccess()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_layar)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_elemen)))

        OutlinedTextField(
            value = viewModel.username,
            onValueChange = { viewModel.onUsernameChange(it) },
            label = { Text(stringResource(R.string.label_username)) },
            singleLine = true,
            enabled = !viewModel.loading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_elemen)))

        OutlinedTextField(
            value = viewModel.email,
            onValueChange = { viewModel.onEmailChange(it) },
            label = { Text(stringResource(R.string.label_email)) },
            singleLine = true,
            enabled = !viewModel.loading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_elemen)))

        OutlinedTextField(
            value = viewModel.password,
            onValueChange = { viewModel.onPasswordChange(it) },
            label = { Text(stringResource(R.string.label_password)) },
            singleLine = true,
            enabled = !viewModel.loading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        viewModel.errorMessage?.let { pesan ->
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_elemen)))
            Text(
                text = pesan,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_elemen)))

        Button(
            onClick = { viewModel.register() },
            enabled = !viewModel.loading &&
                    viewModel.username.isNotBlank() &&
                    viewModel.email.isNotBlank() &&
                    viewModel.password.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (viewModel.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_loading)),
                    strokeWidth = dimensionResource(R.dimen.tebal_loading),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.button_register))
            }
        }

        TextButton(onClick = onNavigateBack) {
            Text(stringResource(R.string.link_to_login))
        }
    }
}