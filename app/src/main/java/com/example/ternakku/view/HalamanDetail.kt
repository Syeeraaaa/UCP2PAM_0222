package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.uicontroller.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    id: String,
    viewModel: HewanViewModel,
    onEditClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(id) {
        viewModel.getDetailHewan(id)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.button_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.errorMessage?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                viewModel.detailHewan?.takeIf { it.id == id }?.let { hewan ->
                    val labelStatus = when (hewan.status) {
                        "terjual" -> R.string.status_terjual
                        else -> R.string.status_tersedia
                    }

                    Text(
                        text = stringResource(R.string.detail_nama, hewan.nama),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(stringResource(R.string.detail_type, hewan.jenis))
                    Text(
                        stringResource(
                            R.string.detail_birth_date,
                            hewan.tanggal_lahir?.take(10) ?: stringResource(R.string.value_empty)
                        )
                    )
                    Text(stringResource(R.string.detail_price, hewan.harga))
                    Text(stringResource(R.string.detail_status, stringResource(labelStatus)))

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { onEditClick(id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.button_edit))
                    }
                }
            }

            if (viewModel.loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}