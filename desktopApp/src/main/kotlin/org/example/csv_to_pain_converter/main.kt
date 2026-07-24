package org.example.csv_to_pain_converter

import androidx.compose.material.MaterialTheme
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.example.csv_to_pain_converter.ui.screens.ClubDataScreen
import org.example.csv_to_pain_converter.ui.screens.FileSelectorScreen
import org.example.csv_to_pain_converter.ui.screens.SummaryScreen
import org.example.csv_to_pain_converter.viewmodel.ConverterViewModel

fun main() = application {
    val viewModel = ConverterViewModel()

    Window(
        onCloseRequest = ::exitApplication,
        title = "CSV to PAIN.008 Converter",
        state = rememberWindowState(
            size = DpSize(700.dp, 750.dp),
            position = WindowPosition.Aligned(androidx.compose.ui.Alignment.Center)
        )
    ) {
        MaterialTheme {
            val state = viewModel.uiState

            when (state.currentStep) {
                1 -> ClubDataScreen(
                    state = state,
                    onCreditorNameChange = viewModel::updateCreditorName,
                    onCreditorIbanChange = viewModel::updateCreditorIban,
                    onCreditorBicChange = viewModel::updateCreditorBic,
                    onCreditorIdChange = viewModel::updateCreditorId,
                    onNextClick = {
                        viewModel.onNextFromStep1Clicked()
                    }
                )
                2 -> FileSelectorScreen(
                    state = state,
                    onSelectFileClick = viewModel::selectCsvFile,
                    onBackClick = {
                        viewModel.goToStep(1)
                    },
                    onNextClick = {
                        viewModel.onNextFromStep2Clicked()
                    }
                )
                3 -> SummaryScreen(
                    state = state,
                    onBackClick = { viewModel.goToStep(2) },
                    onGenerateXmlClick = { viewModel.generateAndSaveXml() }
                )
            }
        }
    }
}