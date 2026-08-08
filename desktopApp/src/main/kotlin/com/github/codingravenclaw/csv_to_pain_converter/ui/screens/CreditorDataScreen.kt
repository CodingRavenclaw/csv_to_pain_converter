package com.github.codingravenclaw.csv_to_pain_converter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.codingravenclaw.csv_to_pain_converter.ui.components.ValidatedInputField
import com.github.codingravenclaw.csv_to_pain_converter.ui.state.ConverterUiState
import com.github.codingravenclaw.csv_to_pain_converter.services.IbanService

@Composable
fun ClubDataScreen(
    state: ConverterUiState,
    onCreditorNameChange: (String) -> Unit,
    onCreditorIbanChange: (String) -> Unit,
    onCreditorBicChange: (String) -> Unit,
    onCreditorIdChange: (String) -> Unit,
    onNextClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Schritt 1: Bankdaten des Zahlungsempfängers",
                style = MaterialTheme.typography.h5,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Diese Daten werden als Empfänger in der SEPA XML hinterlegt.",
                style = MaterialTheme.typography.body2,
                color = Color.Gray
            )
        }

        Divider()

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = 2.dp,
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ValidatedInputField(
                    value = state.creditorName,
                    onValueChange = onCreditorNameChange,
                    label = "Zahlungsempfänger",
                    showError = state.showValidationErrors && state.creditorName.isBlank(),
                    errorMessage = "Bitte gib den Namen des Zahlungsempfängers ein."
                )

                ValidatedInputField(
                    value = state.creditorId,
                    onValueChange = onCreditorIdChange,
                    label = "Gläubiger-ID, z.B. DE98ZZZ...",
                    showError = state.showValidationErrors && state.creditorId.isBlank(),
                    errorMessage = "Bitte gib die Gläubiger-ID ein."
                )

                ValidatedInputField(
                    value = state.creditorIban,
                    onValueChange = onCreditorIbanChange,
                    label = "IBAN des Zahlungsempfängers",
                    showError = state.showValidationErrors && !IbanService.isValidIban(state.creditorIban),
                    errorMessage = if (state.creditorIban.isBlank()) "Bitte gib eine IBAN ein." else "Ungültige IBAN (Prüfziffer oder Länge falsch).",
                    visualTransformation = com.github.codingravenclaw.csv_to_pain_converter.ui.transformations.IbanTransformation()
                )

                ValidatedInputField(
                    value = state.creditorBic,
                    onValueChange = onCreditorBicChange,
                    label = "BIC des Zahlungsempfängers (optional, wird automatisch gefunden)",
                    showError = state.showValidationErrors && state.creditorBic.isBlank(),
                    errorMessage = "Bitte gib die BIC des Zahlungsempfängers ein."
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onNextClick,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Weiter zu Schritt 2 →")
            }
        }
    }
}