package com.github.codingravenclaw.csv_to_pain_converter.services

import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import java.io.File
import java.math.BigDecimal

object ParserService {

    /**
     * Parses a semicolon-separated CSV file containing member direct debit data into a list
     * of [DirectDebitTransaction] objects.
     *
     * Automatically detects and skips a potential header row if the first line contains the column name "IBAN".
     * Trims surrounding whitespace and quotes from each cell, concatenates first and last names,
     * and normalizes German currency formats (e.g., converting commas to dots and stripping '€' symbols).
     *
     * Expected CSV column order (minimum 7 columns):
     * `First Name ; Last Name ; IBAN ; BIC ; Amount ; Remittance Info ; Mandate ID`
     *
     * @param file The CSV [File] to read and parse.
     * @return A list of valid [DirectDebitTransaction] items extracted from the file, or an empty list if the file
     *  is empty or invalid.
     */
    fun parseCsv(file: File): List<DirectDebitTransaction> {
        val lines: List<String> = file.readLines()
        if (lines.isEmpty()) return emptyList()
        val transactions: MutableList<DirectDebitTransaction> = mutableListOf()
        val dataLines: List<String> = if (lines.first().contains("IBAN", ignoreCase = true))
            lines.drop(1) else lines

        for (line in dataLines) {
            if (line.isBlank()) continue

            val parts = line.split(";").map {
                it.trim().trim('"')
            }

            if (parts.size >= 7) {
                val firstName: String = parts[0]
                val lastName: String = parts[1]
                val fullName: String = "$firstName $lastName".trim()

                val iban: String = parts[2]
                val bic: String? = parts[3].ifBlank { null }

                val amountClean: String = parts[4]
                    .replace(",", ".")
                    .replace("€", "").trim()
                val amount: BigDecimal = amountClean.toBigDecimalOrNull() ?: BigDecimal.ZERO

                val remittanceInfo: String = parts[5]
                val mandateId: String = parts[6]

                transactions.add(
                    DirectDebitTransaction(
                        debtorName = fullName,
                        debtorIban = iban,
                        debtorBic = bic,
                        amount = amount,
                        remittanceInfo = remittanceInfo,
                        mandateId = mandateId
                    )
                )
            }
        }
        return transactions
    }
}