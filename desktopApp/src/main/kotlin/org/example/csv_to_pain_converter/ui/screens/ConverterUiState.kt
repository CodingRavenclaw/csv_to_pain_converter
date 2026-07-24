package org.example.csv_to_pain_converter.ui.screens

data class ConverterUiState(
    val currentStep: Int = 1,

    val selectedFile: java.io.File? = null,
    val selectedFileName: String? = null,

    val creditorName: String = "",
    val creditorIban: String = "",
    val creditorBic: String = "",
    val creditorId: String = "",

    val showValidationErrors: Boolean = false,

    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)