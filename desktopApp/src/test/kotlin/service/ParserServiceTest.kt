package service

import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import com.github.codingravenclaw.csv_to_pain_converter.services.ParserService.parseCsv
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.math.BigDecimal
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ParserServiceTest {

    @Test
    fun `parseCsv parses standard CSV with header correctly`(@TempDir tempDir: Path) {
        val csvFile = File(tempDir.toFile(), "test.csv")
        csvFile.writeText(
            """
            Vorname;Nachname;IBAN;BIC;Betrag;Verwendungszweck;Mandats-ID
            Max;Mustermann;DE89370400440532013000;GENODED1DKE;45,50;Beitrag 2026;MAND-100
            Erika;Musterfrau;DE12345678901234567890;;12.00 €;Beitrag 2026;MAND-101
            """.trimIndent()
        )

        val transactions: List<DirectDebitTransaction> = parseCsv(csvFile)

        assertEquals(2, transactions.size)

        val tx1: DirectDebitTransaction = transactions[0]
        assertEquals("Max Mustermann", tx1.debtorName)
        assertEquals("DE89370400440532013000", tx1.debtorIban)
        assertEquals("GENODED1DKE", tx1.debtorBic)
        assertEquals(BigDecimal("45.50"), tx1.amount)
        assertEquals("Beitrag 2026", tx1.remittanceInfo)
        assertEquals("MAND-100", tx1.mandateId)

        val tx2: DirectDebitTransaction = transactions[1]
        assertEquals("Erika Musterfrau", tx2.debtorName)
        assertNull(tx2.debtorBic, "Leere BIC sollte null sein")
        assertEquals(BigDecimal("12.00"), tx2.amount)
    }

    @Test
    fun `parseCsv ignores header line correctly`(@TempDir tempDir: Path) {
        val csvFile = File(tempDir.toFile(), "header_test.csv")
        csvFile.writeText(
            """
            Vorname;Nachname;IBAN;BIC;Betrag;Verwendungszweck;Mandats-ID
            John;Doe;DE11223344556677889900;BIC123;50,00;Test;MAND-1
            """.trimIndent()
        )

        val transactions: List<DirectDebitTransaction> = parseCsv(csvFile)

        assertEquals(1, transactions.size)
        assertEquals("John Doe", transactions[0].debtorName)
    }

    @Test
    fun `parseCsv returns empty list on empty file`(@TempDir tempDir: Path) {
        val emptyFile = File(tempDir.toFile(), "empty.csv")
        emptyFile.writeText("")

        val transactions: List<DirectDebitTransaction> = parseCsv(emptyFile)

        assertTrue(transactions.isEmpty())
    }

    @Test
    fun `parseCsv skips invalid lines with less than 7 columns`(@TempDir tempDir: Path) {
        val csvFile = File(tempDir.toFile(), "invalid.csv")
        csvFile.writeText(
            """
            Vorname;Nachname;IBAN;BIC;Betrag;Verwendungszweck;Mandats-ID
            Unvollständig;Zeile;DE123;BIC;10.00
            Max;Mustermann;DE89370400440532013000;GENODED1DKE;45.50;Beitrag 2026;MAND-100
            """.trimIndent()
        )

        val transactions: List<DirectDebitTransaction> = parseCsv(csvFile)

        assertEquals(1, transactions.size)
        assertEquals("Max Mustermann", transactions[0].debtorName)
    }
}