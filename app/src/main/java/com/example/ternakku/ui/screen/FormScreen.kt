package com.example.ternakku.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.components.ButtonLoadingIndicator
import com.example.ternakku.ui.components.ErrorView
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.FormViewModel
import com.example.ternakku.utils.formatRupiah
import com.example.ternakku.utils.formatTanggal
import com.example.ternakku.utils.millisToTanggal
import com.example.ternakku.utils.tanggalToMillis

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: FormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            Toast.makeText(context, uiState.successMessage ?: "Data tersimpan", Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        val loadError = uiState.loadError

        if (uiState.isLoading) {
            LoadingView(modifier = Modifier.padding(innerPadding))
        } else if (loadError != null) {
            ErrorView(
                message = loadError,
                onRetry = viewModel::loadHewan,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = uiState.nama,
                    onValueChange = viewModel::onNamaChange,
                    label = { Text("Nama Hewan") },
                    placeholder = { Text("Contoh: Sapi Limosin 01") },
                    isError = uiState.namaError != null,
                    supportingText = { uiState.namaError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.jenis,
                    onValueChange = viewModel::onJenisChange,
                    label = { Text("Jenis") },
                    placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                    isError = uiState.jenisError != null,
                    supportingText = { uiState.jenisError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.harga,
                    onValueChange = viewModel::onHargaChange,
                    label = { Text("Harga") },
                    prefix = { Text("Rp ") },
                    isError = uiState.hargaError != null,
                    supportingText = {
                        val hargaError = uiState.hargaError
                        val hargaAngka = uiState.harga.toIntOrNull()
                        when {
                            hargaError != null -> Text(hargaError)
                            hargaAngka != null -> Text(formatRupiah(hargaAngka))
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // TextField hanya-baca; lapisan Box transparan di atasnya membuka DatePicker saat diklik
                Box {
                    OutlinedTextField(
                        value = if (uiState.tanggalLahir.isBlank()) "" else formatTanggal(uiState.tanggalLahir),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal Lahir (opsional)") },
                        placeholder = { Text("Pilih tanggal") },
                        trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }
                if (uiState.tanggalLahir.isNotBlank()) {
                    TextButton(onClick = { viewModel.onTanggalLahirChange("") }) {
                        Text("Kosongkan tanggal lahir")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Status", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.status == StatusHewan.TERSEDIA,
                        onClick = { viewModel.onStatusChange(StatusHewan.TERSEDIA) },
                        label = { Text("Tersedia") }
                    )
                    FilterChip(
                        selected = uiState.status == StatusHewan.TERJUAL,
                        onClick = { viewModel.onStatusChange(StatusHewan.TERJUAL) },
                        label = { Text("Terjual") }
                    )
                }

                uiState.errorMessage?.let { message ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = message, color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = viewModel::save,
                    enabled = !uiState.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    when {
                        uiState.isSaving -> ButtonLoadingIndicator()
                        uiState.isEdit -> Text("Simpan Perubahan")
                        else -> Text("Simpan")
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        TanggalLahirPickerDialog(
            initialTanggal = uiState.tanggalLahir,
            onTanggalSelected = { tanggal ->
                viewModel.onTanggalLahirChange(tanggal)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TanggalLahirPickerDialog(
    initialTanggal: String,
    onTanggalSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = tanggalToMillis(initialTanggal),
        selectableDates = object : SelectableDates {
            // tanggal lahir tidak boleh di masa depan
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis <= System.currentTimeMillis()
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = datePickerState.selectedDateMillis
                if (millis != null) onTanggalSelected(millisToTanggal(millis)) else onDismiss()
            }) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
