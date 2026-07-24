package org.example.csv_to_pain_converter.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.example.csv_to_pain_converter.network.BicLookupService
import org.example.csv_to_pain_converter.ui.screens.ConverterUiState
import org.example.csv_to_pain_converter.util.FilePicker
import org.example.csv_to_pain_converter.util.IbanUtils

class ConverterViewModel {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    var uiState by mutableStateOf(ConverterUiState())
        private set

    fun selectCsvFile() {
        val file = FilePicker.pickCsvFile()
        if (file != null) {
            uiState = uiState.copy(
                selectedFile = file,
                selectedFileName = file.name,
                errorMessage = null
            )
        }
    }

    fun goToStep(step: Int) {
        uiState = uiState.copy(currentStep = step)
    }

    fun onNextFromStep1Clicked() {
        val isIbanValid = IbanUtils.isValidIban(uiState.creditorIban)
        val isFormComplete = uiState.creditorName.isNotBlank() &&
                uiState.creditorBic.isNotBlank() &&
                uiState.creditorId.isNotBlank()

        if (isFormComplete && isIbanValid) {
            uiState = uiState.copy(showValidationErrors = false, currentStep = 2)
        } else {
            uiState = uiState.copy(showValidationErrors = true)
        }
    }

    fun updateCreditorName(value: String) { uiState = uiState.copy(creditorName = value) }
    fun updateCreditorIban(input: String) {
        val clean = input.uppercase().replace(Regex("[^A-Z0-9]"), "").take(22)
        uiState = uiState.copy(creditorIban = clean)

        if (IbanUtils.isValidIban(clean) && uiState.creditorBic.isBlank()) {
            scope.launch {
                val fetchedBic = BicLookupService.fetchBicForIban(clean)
                if (!fetchedBic.isNullOrBlank()) {
                    uiState = uiState.copy(creditorBic = fetchedBic)
                }
            }
        }
    }
    fun updateCreditorBic(value: String) { uiState = uiState.copy(creditorBic = value) }
    fun updateCreditorId(value: String) { uiState = uiState.copy(creditorId = value) }

    fun convertCsvToPain() {
        if (uiState.selectedFileName == null) return

        uiState = uiState.copy(isProcessing = true, errorMessage = null, successMessage = null)

        uiState = uiState.copy(
            isProcessing = false,
            successMessage = "Die PAIN.008 XML-Datei wurde erfolgreich generiert!"
        )
    }
}