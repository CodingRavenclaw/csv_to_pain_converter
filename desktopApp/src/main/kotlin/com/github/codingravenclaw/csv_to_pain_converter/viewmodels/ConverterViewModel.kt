package com.github.codingravenclaw.csv_to_pain_converter.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import com.github.codingravenclaw.csv_to_pain_converter.services.BicService
import com.github.codingravenclaw.csv_to_pain_converter.ui.state.ConverterUiState
import com.github.codingravenclaw.csv_to_pain_converter.services.ParserService
import com.github.codingravenclaw.csv_to_pain_converter.services.FilePickerService
import com.github.codingravenclaw.csv_to_pain_converter.services.IbanService
import com.github.codingravenclaw.csv_to_pain_converter.services.Pain008XmlGeneratorService
import java.io.File
import java.time.LocalDate

class ConverterViewModel {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    var uiState by mutableStateOf(ConverterUiState())
        private set

    /**
     * Updates the current wizard step in the UI state.
     *
     * @param step The target step index to navigate to.
     */
    fun goToStep(step: Int) {
        uiState = uiState.copy(currentStep = step)
    }

    /**
     * Validates the debitors bank details form input and advances to Step 2 if valid.
     */
    fun onNextFromStep1Clicked() {
        val isIbanValid: Boolean = IbanService.isValidIban(uiState.creditorIban)
        val isFormComplete: Boolean = uiState.creditorName.isNotBlank() &&
                uiState.creditorBic.isNotBlank() &&
                uiState.creditorId.isNotBlank()

        if (isFormComplete && isIbanValid) {
            uiState = uiState.copy(showValidationErrors = false, currentStep = 2)
        } else {
            uiState = uiState.copy(showValidationErrors = true)
        }
    }

    /**
     * Validates the selected CSV file and advances the wizard to Step 3 (Summary).
     */
    fun onNextFromStep2Clicked() {
        val file: File? = uiState.selectedFile

        if (file != null && file.exists()) {
            val transactions: List<DirectDebitTransaction> = ParserService.parseCsv(file)

            if (transactions.isNotEmpty()) {
                uiState = uiState.copy(
                    parsedTransactions = transactions,
                    errorMessage = null,
                    currentStep = 3
                )
            } else {
                uiState = uiState.copy(
                    errorMessage = "Die ausgewählte CSV-Datei enthält keine gültigen Datensätze."
                )
            }
        } else {
            uiState = uiState.copy(
                errorMessage = "Bitte wähle zuerst eine gültige CSV-Datei aus."
            )
        }
    }

    /**
     * Updates the creditor (club) name in the UI state.
     *
     * @param value The new creditor name entered by the user.
     */
    fun updateCreditorName(value: String) {
        uiState = uiState.copy(creditorName = value)
    }

    /**
     * Updates the creditor (club) IBAN in the UI state.
     *
     * @param input The new IBAN entered by the user.
     */
    fun updateCreditorIban(input: String) {
        val clean: String = input.uppercase().replace(Regex("[^A-Z0-9]"), "").take(22)
        uiState = uiState.copy(creditorIban = clean)

        if (IbanService.isValidIban(clean) && uiState.creditorBic.isBlank()) {
            scope.launch {
                val fetchedBic: String? = BicService.fetchBicForIban(clean)
                if (!fetchedBic.isNullOrBlank()) {
                    uiState = uiState.copy(creditorBic = fetchedBic)
                }
            }
        }
    }

    /**
     * Updates the creditor (club) BIC in the UI state.
     *
     * @param value The new BIC entered by the user.
     */
    fun updateCreditorBic(value: String) {
        uiState = uiState.copy(creditorBic = value)
    }

    /**
     * Updates the creditor (club) ID in the UI state.
     *
     * @param value The new ID entered by the user.
     */
    fun updateCreditorId(value: String) {
        uiState = uiState.copy(creditorId = value)
    }

    /**
     * Triggers the native file picker to let the user select a CSV file and processes its content.
     */
    fun selectCsvFile() {
        val file = FilePickerService.pickCsvFile()
        if (file != null) {
            val transactions: List<DirectDebitTransaction> = ParserService.parseCsv(file)
            uiState = uiState.copy(
                selectedFile = file,
                selectedFileName = file.name,
                parsedTransactions = transactions,
                errorMessage = if (transactions.isEmpty()) "Die CSV-Datei enthält keine gültigen Datensätze." else null
            )
        }
    }

    /**
     * Asynchronously generates the SEPA PAIN.008 XML content and saves it to a user-selected file.
     */
    fun generateAndSaveXml() {
        val transactions: List<DirectDebitTransaction> = uiState.parsedTransactions

        if (transactions.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Keine Transaktionen zum Exportieren vorhanden.")
            return
        }

        uiState = uiState.copy(isProcessing = true, errorMessage = null, successMessage = null)

        scope.launch {
            try {
                val xmlContent: String = Pain008XmlGeneratorService.generateXml(
                    clubState = uiState,
                    transactions = transactions,
                    requestedCollectionDate = LocalDate.now().plusDays(2)
                )

                val suggestedName = "SEPA_Lastschrift_${uiState.creditorName.replace(" ", "_")}.xml"
                val targetFile: File? = FilePickerService.saveXmlFile(suggestedName)

                if (targetFile != null) {
                    targetFile.writeText(xmlContent, Charsets.UTF_8)

                    uiState = uiState.copy(
                        isProcessing = false,
                        successMessage = "SEPA XML-Datei erfolgreich gespeichert unter: ${targetFile.name}"
                    )
                } else {
                    uiState = uiState.copy(isProcessing = false)
                }

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isProcessing = false,
                    errorMessage = "Fehler bei der XML-Generierung: ${e.message}"
                )
            }
        }
    }
}