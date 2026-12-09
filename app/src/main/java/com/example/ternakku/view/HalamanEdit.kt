package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewanRequest
import com.example.ternakku.uicontroller.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEdit(
    id: String,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var tampilkanError by remember { mutableStateOf(false) }
    var pernahMenyimpan by remember { mutableStateOf(false) }

    // Ambil data hewan yang akan diedit
    LaunchedEffect(id) {
        viewModel.getDetailHewan(id)
    }

    // Isi form otomatis setelah data didapat
    LaunchedEffect(viewModel.detailHewan) {
        viewModel.detailHewan?.takeIf { it.id == id }?.let { hewan ->
            nama = hewan.nama
            jenis = hewan.jenis
            // take(10): ambil "yyyy-MM-dd" saja kalau server mengirim format ISO lengkap
            tanggalLahir = hewan.tanggal_lahir.orEmpty().take(10)
            harga = hewan.harga.toString()
            status = hewan.status
        }
    }

    // Kembali setelah proses simpan selesai tanpa error
    LaunchedEffect(viewModel.saving) {
        if (viewModel.saving) {
            pernahMenyimpan = true
        } else if (pernahMenyimpan && viewModel.errorMessage == null) {
            onNavigateBack()
        }
    }

    val hargaInt = harga.toIntOrNull()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.form_edit_title)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormHewan(
                nama = nama,
                onNamaChange = { nama = it },
                jenis = jenis,
                onJenisChange = { jenis = it },
                tanggalLahir = tanggalLahir,
                onTanggalLahirChange = { tanggalLahir = it },
                harga = harga,
                onHargaChange = { nilai -> harga = nilai.filter { it.isDigit() } },
                status = status,
                onStatusChange = { status = it },
                tampilkanError = tampilkanError,
                errorMessage = viewModel.errorMessage,
                saving = viewModel.saving,
                tombolAktif = !viewModel.loading,
                onSimpan = {
                    if (nama.isNotBlank() && jenis.isNotBlank() && hargaInt != null &&
                        !tanggalMelebihiHariIni(tanggalLahir)
                    ) {
                        viewModel.updateHewan(
                            id,
                            DataHewanRequest(
                                nama.trim(),
                                jenis.trim(),
                                tanggalLahir.trim(),
                                hargaInt,
                                status
                            )
                        )
                    } else {
                        tampilkanError = true
                    }
                }
            )
        }
    }
}