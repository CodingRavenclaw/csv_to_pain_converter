package org.example.csv_to_pain_converter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FileSelectorScreen(
    state: ConverterUiState,
    onSelectFileClick: () -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderSection()
        Divider()
        CsvRequirementsCard()
        FileSelectionCard(
            selectedFileName = state.selectedFileName,
            onSelectFileClick = onSelectFileClick
        )
        FeedbackMessages(
            errorMessage = state.errorMessage,
            successMessage = state.successMessage
        )
        Spacer(modifier = Modifier.weight(1f))
        NavigationActionRow(
            state = state,
            onBackClick = onBackClick,
            onNextClick = onNextClick
        )
    }
}

@Composable
private fun HeaderSection() {
    Column {
        Text(
            text = "Schritt 2: CSV-Datei auswählen",
            style = MaterialTheme.typography.h5,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Wähle hier nun die entsprechende CSV-Datei aus.",
            style = MaterialTheme.typography.body2,
            color = Color.Gray
        )
    }
}

@Composable
private fun CsvRequirementsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color(0xFFF5F5F5),
        elevation = 0.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📋 Anforderungen an die CSV-Datei:",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.subtitle1
            )
            Text(
                text = "Damit die Konvertierung klappt, muss die CSV folgende 7 Spalten (getrennt durch Semikolon ;) enthalten:",
                style = MaterialTheme.typography.body2
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(4.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Vorname ; Nachname ; IBAN ; BIC ; Betrag ; Verwendungszweck ; Mandats-ID",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            }

            Text(
                text = "• Trennzeichen: Semikolon ( ; )\n" +
                        "• Vor- und Nachname werden für das SEPA-Mandat automatisch zusammengefügt\n" +
                        "• Betrag: z. B. 45,00 oder 45.00\n" +
                        "• Mandats-ID: Eindeutige Kennung des Mitgliedsmandats",
                style = MaterialTheme.typography.caption,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
private fun FileSelectionCard(
    selectedFileName: String?,
    onSelectFileClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedFileName != null) {
                Text(
                    text = "Ausgewählte Datei:",
                    style = MaterialTheme.typography.caption,
                    color = Color.Gray
                )
                Text(
                    text = selectedFileName,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Text(text = "Keine CSV-Datei ausgewählt")
            }

            OutlinedButton(onClick = onSelectFileClick) {
                Text(if (selectedFileName == null) "CSV-Datei auswählen" else "Andere Datei wählen")
            }
        }
    }
}

@Composable
private fun FeedbackMessages(
    errorMessage: String?,
    successMessage: String?
) {
    if (errorMessage != null) {
        Card(
            backgroundColor = Color(0xFFFFEBEE),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = errorMessage,
                color = Color.Red,
                modifier = Modifier.padding(12.dp)
            )
        }
    }

    if (successMessage != null) {
        Card(
            backgroundColor = Color(0xFFE8F5E9),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "✓", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                Text(text = successMessage, color = Color(0xFF2E7D32))
            }
        }
    }
}

@Composable
private fun NavigationActionRow(
    state: ConverterUiState,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("Zurück")
        }

        Button(
            onClick = onNextClick,
            enabled = state.selectedFile != null && state.parsedTransactions.isNotEmpty(),
            modifier = Modifier
                .weight(2f)
                .height(48.dp)
        ) {
            Text("Weiter zur Zusammenfassung →")
        }
    }
}