package org.example.csv_to_pain_converter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal

@Composable
fun SummaryScreen(
    state: ConverterUiState,
    onBackClick: () -> Unit,
    onGenerateXmlClick: () -> Unit
) {
    val totalAmount = state.parsedTransactions.fold(BigDecimal.ZERO) { acc, tx -> acc.add(tx.amount) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Schritt 3: Zusammenfassung & Kontrolle",
                style = MaterialTheme.typography.h5,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Bitte überprüfe die Vereinsdaten und die eingelesenen Mitgliedsbeiträge vor der Generierung.",
                style = MaterialTheme.typography.body2,
                color = Color.Gray
            )
        }
        Divider()
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = 1.dp,
            backgroundColor = Color(0xFFF8F9FA),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Empfänger: ${state.creditorName}", fontWeight = FontWeight.Bold)
                    Text(text = "Gläubiger-ID: ${state.creditorId}", style = MaterialTheme.typography.caption)
                    Text(text = "IBAN: ${state.creditorIban} | BIC: ${state.creditorBic.ifBlank { "keine" }}", style = MaterialTheme.typography.caption)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Anzahl Buchungen", style = MaterialTheme.typography.caption, color = Color.Gray)
                    Text(text = "${state.parsedTransactions.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "Gesamtsumme: ${String.format("%.2f €", totalAmount)}", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }
        Text(
            text = "Eingelesene Datensätze (${state.selectedFileName ?: "CSV"})",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.subtitle1
        )

        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            elevation = 2.dp,
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TableHeader()
                Divider()
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(state.parsedTransactions) { index, tx ->
                        TableRow(tx = tx, isEven = index % 2 == 0)
                        Divider(color = Color(0xFFEEEEEE))
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBackClick,
                enabled = !state.isProcessing,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("← Zurück")
            }

            Button(
                onClick = onGenerateXmlClick,
                enabled = !state.isProcessing && state.parsedTransactions.isNotEmpty(),
                modifier = Modifier.weight(2f).height(48.dp)
            ) {
                if (state.isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("PAIN.008 XML Datei generieren")
                }
            }
        }
    }
}

@Composable
private fun TableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE0E0E0))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Name", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("IBAN", modifier = Modifier.weight(2.5f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Mandats-ID", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Verwendungszweck", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Betrag", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun TableRow(tx: org.example.csv_to_pain_converter.model.DirectDebitTransaction, isEven: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEven) Color.White else Color(0xFFF9F9F9))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(tx.debtorName, modifier = Modifier.weight(2f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(tx.debtorIban, modifier = Modifier.weight(2.5f), fontSize = 12.sp, maxLines = 1)
        Text(tx.mandateId, modifier = Modifier.weight(1.5f), fontSize = 12.sp, maxLines = 1)
        Text(tx.remittanceInfo, modifier = Modifier.weight(2f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = String.format("%.2f €", tx.amount),
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1B5E20)
        )
    }
}