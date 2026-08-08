package com.github.codingravenclaw.csv_to_pain_converter.ui.state

import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import java.io.File

data class ConverterUiState(
    val currentStep: Int = 1,

    val selectedFile: File? = null,
    val selectedFileName: String? = null,
    val parsedTransactions: List<DirectDebitTransaction> = emptyList(),

    val creditorName: String = "",
    val creditorIban: String = "",
    val creditorBic: String = "",
    val creditorId: String = "",

    val showValidationErrors: Boolean = false,

    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)