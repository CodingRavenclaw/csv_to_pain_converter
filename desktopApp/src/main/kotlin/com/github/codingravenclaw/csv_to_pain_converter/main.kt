package com.github.codingravenclaw.csv_to_pain_converter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.github.codingravenclaw.csv_to_pain_converter.ui.screens.ClubDataScreen
import com.github.codingravenclaw.csv_to_pain_converter.ui.state.ConverterUiState
import com.github.codingravenclaw.csv_to_pain_converter.ui.screens.FileSelectorScreen
import com.github.codingravenclaw.csv_to_pain_converter.ui.screens.SummaryScreen
import com.github.codingravenclaw.csv_to_pain_converter.viewmodels.ConverterViewModel
import java.awt.Dimension

fun main() = application {
    val windowState: WindowState = rememberWindowState(
        size = DpSize(1024.dp, 768.dp),
        position = WindowPosition.Aligned(Alignment.Center)
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "CSV nach PAIN.008 Konverter",
        state = windowState
    ) {
        window.minimumSize = Dimension(850, 600)
        MaterialTheme {
            ConverterApp()
        }
    }
}

@Composable
private fun ConverterApp(
    viewModel: ConverterViewModel = remember { ConverterViewModel() },
) {
    val state: ConverterUiState = viewModel.uiState

    AnimatedContent(
        targetState = state.currentStep,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "StepTransition"
    ) { step ->
        when (step) {
            1 -> ClubDataScreen(
                state = state,
                onCreditorNameChange = viewModel::updateCreditorName,
                onCreditorIbanChange = viewModel::updateCreditorIban,
                onCreditorBicChange = viewModel::updateCreditorBic,
                onCreditorIdChange = viewModel::updateCreditorId,
                onNextClick = viewModel::onNextFromStep1Clicked
            )
            2 -> FileSelectorScreen(
                state = state,
                onSelectFileClick = viewModel::selectCsvFile,
                onBackClick = { viewModel.goToStep(1) },
                onNextClick = viewModel::onNextFromStep2Clicked
            )
            3 -> SummaryScreen(
                state = state,
                onBackClick = { viewModel.goToStep(2) },
                onGenerateXmlClick = viewModel::generateAndSaveXml
            )
        }
    }
}