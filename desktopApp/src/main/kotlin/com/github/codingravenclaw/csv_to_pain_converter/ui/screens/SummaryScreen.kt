package com.github.codingravenclaw.csv_to_pain_converter.ui.screens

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
import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import com.github.codingravenclaw.csv_to_pain_converter.ui.state.ConverterUiState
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
        HeaderSection()
        Divider()

        CreditorSummaryCard(
            creditorName = state.creditorName,
            creditorId = state.creditorId,
            creditorIban = state.creditorIban,
            creditorBic = state.creditorBic,
            transactionCount = state.parsedTransactions.size,
            totalAmount = totalAmount
        )

        Text(
            text = "Eingelesene Datensätze (${state.selectedFileName ?: "CSV"})",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.subtitle1
        )

        TransactionTable(
            transactions = state.parsedTransactions,
            modifier = Modifier.weight(1f)
        )

        FeedbackMessages(
            errorMessage = state.errorMessage,
            successMessage = state.successMessage
        )

        NavigationActionRow(
            isProcessing = state.isProcessing,
            hasTransactions = state.parsedTransactions.isNotEmpty(),
            onBackClick = onBackClick,
            onGenerateXmlClick = onGenerateXmlClick
        )
    }
}

@Composable
private fun HeaderSection() {
    Column {
        Text(
            text = "Schritt 3: Zusammenfassung & Kontrolle",
            style = MaterialTheme.typography.h5,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Bitte überprüfe die Daten des Zahlungsempfängers und der Debitoren.",
            style = MaterialTheme.typography.body2,
            color = Color.Gray
        )
    }
}

@Composable
private fun CreditorSummaryCard(
    creditorName: String,
    creditorId: String,
    creditorIban: String,
    creditorBic: String,
    transactionCount: Int,
    totalAmount: BigDecimal
) {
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
                Text(text = "Empfänger: $creditorName", fontWeight = FontWeight.Bold)
                Text(text = "Gläubiger-ID: $creditorId", style = MaterialTheme.typography.caption)
                Text(text = "IBAN: $creditorIban | BIC: ${creditorBic.ifBlank { "keine" }}", style = MaterialTheme.typography.caption)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Anzahl Buchungen", style = MaterialTheme.typography.caption, color = Color.Gray)
                Text(text = "$transactionCount", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "Gesamtsumme: ${String.format("%.2f €", totalAmount)}", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            }
        }
    }
}

@Composable
private fun TransactionTable(
    transactions: List<DirectDebitTransaction>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = 2.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TableHeader()
            Divider()
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(transactions) { index, tx ->
                    TableRow(tx = tx, isEven = index % 2 == 0)
                    Divider(color = Color(0xFFEEEEEE))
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
        Text("IBAN", modifier = Modifier.weight(2.2f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("BIC", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Mandatsreferenz", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Verwendungszweck", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("Betrag", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun TableRow(tx: DirectDebitTransaction, isEven: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEven) Color.White else Color(0xFFF9F9F9))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(tx.debtorName, modifier = Modifier.weight(2f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(tx.debtorIban, modifier = Modifier.weight(2.2f), fontSize = 12.sp, maxLines = 1)
        Text(
            text = tx.debtorBic.takeIf { !it.isNullOrBlank() } ?: "-",
            modifier = Modifier.weight(1.3f),
            fontSize = 12.sp,
            maxLines = 1
        )
        Text(tx.mandateId, modifier = Modifier.weight(1.3f), fontSize = 12.sp, maxLines = 1)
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

@Composable
private fun FeedbackMessages(
    errorMessage: String?,
    successMessage: String?
) {
    if (errorMessage != null) {
        Card(
            backgroundColor = Color(0xFFFFEBEE),
            modifier = Modifier.fillMaxWidth(),
            elevation = 0.dp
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
            modifier = Modifier.fillMaxWidth(),
            elevation = 0.dp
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
    isProcessing: Boolean,
    hasTransactions: Boolean,
    onBackClick: () -> Unit,
    onGenerateXmlClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onBackClick,
            enabled = !isProcessing,
            modifier = Modifier.weight(1f).height(48.dp)
        ) {
            Text("← Zurück")
        }

        Button(
            onClick = onGenerateXmlClick,
            enabled = !isProcessing && hasTransactions,
            modifier = Modifier.weight(2f).height(48.dp)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("PAIN.008 XML Datei generieren")
            }
        }
    }
}