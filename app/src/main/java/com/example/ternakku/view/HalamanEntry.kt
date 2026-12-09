package com.example.ternakku.view

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewanRequest
import com.example.ternakku.uicontroller.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Pasangan nilai ke server dan label tampilan (dipakai juga oleh HalamanEdit)
internal val DAFTAR_STATUS = listOf(
    "tersedia" to R.string.status_tersedia,
    "terjual" to R.string.status_terjual
)

// Konversi tanggal untuk DatePicker.
// DatePicker bekerja dalam milidetik UTC, server memakai teks "yyyy-MM-dd".
private fun formatTanggal() =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

internal fun millisKeTanggal(millis: Long): String =
    formatTanggal().format(Date(millis))

internal fun tanggalKeMillis(tanggal: String): Long? =
    try {
        // take(10) supaya "2024-05-12T00:00:00.000Z" juga bisa dibaca
        formatTanggal().parse(tanggal.take(10))?.time
    } catch (_: Exception) {
        null
    }

// ===== Batas tanggal lahir: tidak boleh melebihi hari ini =====

/** Tanggal hari ini menurut jam HP, format "yyyy-MM-dd". */
internal fun tanggalHariIni(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** true kalau tanggal diisi dan jatuh SETELAH hari ini (besok, tahun depan, dst). */
internal fun tanggalMelebihiHariIni(tanggal: String): Boolean =
    tanggal.isNotBlank() && tanggal.take(10) > tanggalHariIni()   // format yyyy-MM-dd bisa dibandingkan sebagai teks

/** Aturan untuk DatePicker: tanggal & tahun setelah hari ini tidak bisa dipilih (abu-abu). */
@OptIn(ExperimentalMaterial3Api::class)
private object TanggalSampaiHariIni : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis <= (tanggalKeMillis(tanggalHariIni()) ?: Long.MAX_VALUE)

    override fun isSelectableYear(year: Int): Boolean =
        year <= Calendar.getInstance().get(Calendar.YEAR)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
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
                title = { Text(stringResource(R.string.form_add_title)) },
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
                tombolAktif = true,
                onSimpan = {
                    if (nama.isNotBlank() && jenis.isNotBlank() && hargaInt != null &&
                        !tanggalMelebihiHariIni(tanggalLahir)
                    ) {
                        viewModel.insertHewan(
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

// Isi form (field + error + tombol Simpan), dipakai oleh HalamanEntry dan HalamanEdit
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FormHewan(
    nama: String,
    onNamaChange: (String) -> Unit,
    jenis: String,
    onJenisChange: (String) -> Unit,
    tanggalLahir: String,
    onTanggalLahirChange: (String) -> Unit,
    harga: String,
    onHargaChange: (String) -> Unit,
    status: String,
    onStatusChange: (String) -> Unit,
    tampilkanError: Boolean,
    errorMessage: String?,
    saving: Boolean,
    tombolAktif: Boolean,
    onSimpan: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var tampilkanKalender by remember { mutableStateOf(false) }

    // Menekan kolom tanggal di mana saja juga membuka kalender
    val interaksiTanggal = remember { MutableInteractionSource() }
    val tanggalDitekan by interaksiTanggal.collectIsPressedAsState()
    LaunchedEffect(tanggalDitekan) {
        if (tanggalDitekan && !saving) tampilkanKalender = true
    }
    val labelStatus = stringResource(
        DAFTAR_STATUS.firstOrNull { it.first == status }?.second ?: R.string.status_tersedia
    )

    OutlinedTextField(
        value = nama,
        onValueChange = onNamaChange,
        label = { Text(stringResource(R.string.label_name)) },
        singleLine = true,
        isError = tampilkanError && nama.isBlank(),
        enabled = !saving,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = jenis,
        onValueChange = onJenisChange,
        label = { Text(stringResource(R.string.label_type)) },
        singleLine = true,
        isError = tampilkanError && jenis.isBlank(),
        enabled = !saving,
        modifier = Modifier.fillMaxWidth()
    )

    // Pesan merah di bawah kolom tanggal kalau tanggal melebihi hari ini
    val pesanErrorTanggal: (@Composable () -> Unit)? =
        if (tanggalMelebihiHariIni(tanggalLahir)) {
            { Text(stringResource(R.string.error_birth_date_future)) }
        } else {
            null
        }

    OutlinedTextField(
        value = tanggalLahir,
        onValueChange = {},              // diisi lewat kalender, bukan diketik
        readOnly = true,
        label = { Text(stringResource(R.string.label_birth_date)) },
        placeholder = { Text("YYYY-MM-DD") },
        trailingIcon = {
            IconButton(
                onClick = { tampilkanKalender = true },
                enabled = !saving
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.label_pick_date)
                )
            }
        },
        interactionSource = interaksiTanggal,
        isError = tanggalMelebihiHariIni(tanggalLahir),
        supportingText = pesanErrorTanggal,
        singleLine = true,
        enabled = !saving,
        modifier = Modifier.fillMaxWidth()
    )

    if (tampilkanKalender) {
        val tahunIni = Calendar.getInstance().get(Calendar.YEAR)
        val stateKalender = rememberDatePickerState(
            // Kalau tanggal lama ternyata di masa depan, kalender dibuka tanpa pilihan
            initialSelectedDateMillis = tanggalKeMillis(tanggalLahir)
                ?.takeIf { !tanggalMelebihiHariIni(tanggalLahir) },
            yearRange = (tahunIni - 30)..tahunIni,   // pilihan tahun maksimal tahun ini
            selectableDates = TanggalSampaiHariIni
        )

        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        stateKalender.selectedDateMillis?.let { millis ->
                            onTanggalLahirChange(millisKeTanggal(millis))
                        }
                        tampilkanKalender = false
                    }
                ) {
                    Text(stringResource(R.string.button_pick))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        ) {
            DatePicker(state = stateKalender)
        }
    }

    OutlinedTextField(
        value = harga,
        onValueChange = onHargaChange,
        label = { Text(stringResource(R.string.label_price)) },
        singleLine = true,
        isError = tampilkanError && harga.toIntOrNull() == null,
        enabled = !saving,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (!saving) expanded = it }
    ) {
        OutlinedTextField(
            value = labelStatus,
            onValueChange = {},
            readOnly = true,
            enabled = !saving,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DAFTAR_STATUS.forEach { (nilai, labelRes) ->
                DropdownMenuItem(
                    text = { Text(stringResource(labelRes)) },
                    onClick = {
                        onStatusChange(nilai)
                        expanded = false
                    }
                )
            }
        }
    }

    errorMessage?.let { pesan ->
        Text(
            text = pesan,
            color = MaterialTheme.colorScheme.error
        )
    }

    Button(
        onClick = onSimpan,
        enabled = tombolAktif && !saving,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (saving) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.button_saving))
        } else {
            Text(stringResource(R.string.button_save))
        }
    }
}