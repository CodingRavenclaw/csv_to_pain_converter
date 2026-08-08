package service

import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import com.github.codingravenclaw.csv_to_pain_converter.services.Pain008XmlGeneratorService.generateXml
import com.github.codingravenclaw.csv_to_pain_converter.ui.state.ConverterUiState
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class Pain008XmlGeneratorServiceTest {

    private lateinit var defaultClubState: ConverterUiState

    @BeforeEach
    fun setUp() {
        defaultClubState = ConverterUiState(
            creditorName = "Sportverein Muster e.V.",
            creditorIban = "DE89 3704 0044 0532 0130 00",
            creditorBic = "GENO DEF1 S10",
            creditorId = "DE98 ZZZ0 0000 0123 45"
        )
    }

    @Test
    fun `generateXml creates valid XML header and control values for multiple transactions`() {
        val transactions: List<DirectDebitTransaction> = listOf(
            createTransaction(amount = BigDecimal("15.50"), endToEndId = "E2E-101"),
            createTransaction(amount = BigDecimal("24.50"), endToEndId = "E2E-102")
        )
        val collectionDate = LocalDate.of(2026, 9, 1)

        val xml: String = generateXml(defaultClubState, transactions, collectionDate)

        assertTrue(xml.contains("""<Document xmlns="urn:iso:std:iso:20022:tech:xsd:pain.008.001.08""""))

        assertTrue(xml.contains("<NbOfTxs>2</NbOfTxs>"))
        assertTrue(xml.contains("<CtrlSum>40.00</CtrlSum>"))

        assertTrue(xml.contains("<ReqdColltnDt>2026-09-01</ReqdColltnDt>"))
    }

    @Test
    fun `generateXml handles empty transaction list correctly`() {
        val xml: String = generateXml(defaultClubState, emptyList())

        assertTrue(xml.contains("<NbOfTxs>0</NbOfTxs>"))
        assertTrue(xml.contains("<CtrlSum>0.00</CtrlSum>"))
        assertFalse(xml.contains("<DrctDbtTxInf>"))
    }

    @Test
    fun `generateXml removes spaces from IBAN, BIC, and Creditor ID`() {
        val transactions = listOf(
            createTransaction(
                debtorIban = "DE12 3456 7890 1234 5678 90",
                debtorBic = "DABA DE FF XXX"
            )
        )

        val xml: String = generateXml(defaultClubState, transactions)

        assertTrue(xml.contains("<IBAN>DE89370400440532013000</IBAN>"))
        assertTrue(xml.contains("<BICFI>GENODEF1S10</BICFI>"))
        assertTrue(xml.contains("<Id>DE98ZZZ00000012345</Id>"))

        assertTrue(xml.contains("<IBAN>DE12345678901234567890</IBAN>"))
        assertTrue(xml.contains("<BICFI>DABADEFFXXX</BICFI>"))
    }

    @Test
    fun `generateXml escapes XML special characters in string fields`() {
        val clubStateWithSpecialChars = defaultClubState.copy(
            creditorName = "Müller & Co. <GmbH> \"Test\" '1'"
        )
        val transactions = listOf(
            createTransaction(
                debtorName = "Tom & Jerry",
                remittanceInfo = "Beitrag > 2026 & 'Sonderbeitrag'",
                endToEndId = "ID<101>",
                mandateId = "MAND/01\"A\""
            )
        )

        val xml: String = generateXml(clubStateWithSpecialChars, transactions)

        assertTrue(xml.contains("<Nm>Müller &amp; Co. &lt;GmbH&gt; &quot;Test&quot; &apos;1&apos;</Nm>"))
        assertTrue(xml.contains("<Nm>Tom &amp; Jerry</Nm>"))
        assertTrue(xml.contains("<Ustrd>Beitrag &gt; 2026 &amp; &apos;Sonderbeitrag&apos;</Ustrd>"))
        assertTrue(xml.contains("<EndToEndId>ID&lt;101&gt;</EndToEndId>"))
        assertTrue(xml.contains("<MndtId>MAND/01&quot;A&quot;</MndtId>"))
    }

    @Test
    fun `generateXml omits optional BIC tags when BICs are blank or null`() {
        val clubStateNoBic: ConverterUiState = defaultClubState.copy(creditorBic = "   ")
        val transactions = listOf(
            createTransaction(debtorBic = null),
            createTransaction(debtorBic = "")
        )

        val xml: String = generateXml(clubStateNoBic, transactions)

        assertFalse(xml.contains("<CdtrAgt>"))
        assertFalse(xml.contains("<DbtrAgt>"))
    }

    private fun createTransaction(
        amount: BigDecimal = BigDecimal("10.00"),
        endToEndId: String = "E2E-SAMPLE",
        mandateId: String = "MANDATE-01",
        mandateSignatureDate: String = "2025-01-01",
        debtorBic: String? = "GENODEF1S10",
        debtorName: String = "Max Mustermann",
        debtorIban: String = "DE12345678901234567890",
        remittanceInfo: String = "Mitgliedsbeitrag"
    ) = DirectDebitTransaction(
        amount = amount,
        endToEndId = endToEndId,
        mandateId = mandateId,
        mandateSignatureDate = mandateSignatureDate,
        debtorBic = debtorBic,
        debtorName = debtorName,
        debtorIban = debtorIban,
        remittanceInfo = remittanceInfo
    )
}