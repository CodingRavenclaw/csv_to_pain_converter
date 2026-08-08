package com.github.codingravenclaw.csv_to_pain_converter.services

import com.github.codingravenclaw.csv_to_pain_converter.model.DirectDebitTransaction
import com.github.codingravenclaw.csv_to_pain_converter.ui.state.ConverterUiState
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Pain008XmlGeneratorService {

    /**
     * Generates a valid SEPA direct debit XML message conforming to the ISO 20022 `pain.008.001.08` standard.
     *
     * Constructs the XML structure including the Group Header (`GrpHdr`), Payment Information (`PmtInf`),
     * and individual transaction records (`DrctDbtTxInf`). Calculates the control sum (`CtrlSum`)
     * and transaction count (`NbOfTxs`) automatically based on the provided transaction list.
     *
     * Configured by default for recurring SEPA Core direct debits (`CORE` / `RCUR`) in Euros (`EUR`).
     * XML-sensitive characters within user-supplied text fields are automatically escaped.
     *
     * @param clubState The [ConverterUiState] containing creditor information (name, IBAN, BIC, creditor ID).
     * @param transactions The list of [DirectDebitTransaction] records representing individual direct debits.
     * @param requestedCollectionDate The requested execution date for the direct debit batch. Defaults to 2 days from now.
     * @return A fully formatted XML string ready to be exported and uploaded to banking portals.
     */
    fun generateXml(
        clubState: ConverterUiState,
        transactions: List<DirectDebitTransaction>,
        requestedCollectionDate: LocalDate = LocalDate.now().plusDays(2)
    ): String {
        val totalAmount: BigDecimal = transactions.fold(BigDecimal.ZERO) { acc, tx -> acc.add(tx.amount) }
        val formattedTotal: String = String.format(Locale.US, "%.2f", totalAmount)
        val transactionCount: Int = transactions.size

        val now: LocalDateTime = LocalDateTime.now()
        val creationDateTime: String = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"))
        val collectionDateStr: String = requestedCollectionDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

        val msgId = "MSG-${System.currentTimeMillis()}"
        val pmtInfId = "PMT-${System.currentTimeMillis()}"

        return buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<Document xmlns="urn:iso:std:iso:20022:tech:xsd:pain.008.001.08" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">""")
            appendLine("  <CstmrDrctDbtInitn>")

            // --- GROUP HEADER ---
            appendLine("    <GrpHdr>")
            appendLine("      <MsgId>$msgId</MsgId>")
            appendLine("      <CreDtTm>$creationDateTime</CreDtTm>")
            appendLine("      <NbOfTxs>$transactionCount</NbOfTxs>")
            appendLine("      <CtrlSum>$formattedTotal</CtrlSum>")
            appendLine("      <InitgPty>")
            appendLine("        <Nm>${escapeXml(clubState.creditorName)}</Nm>")
            appendLine("      </InitgPty>")
            appendLine("    </GrpHdr>")

            // --- PAYMENT INFORMATION ---
            appendLine("    <PmtInf>")
            appendLine("      <PmtInfId>$pmtInfId</PmtInfId>")
            appendLine("      <PmtMtd>DD</PmtMtd>")
            appendLine("      <NbOfTxs>$transactionCount</NbOfTxs>")
            appendLine("      <CtrlSum>$formattedTotal</CtrlSum>")

            // Payment Type Info
            appendLine("      <PmtTpInf>")
            appendLine("        <SvcLvl><Cd>SEPA</Cd></SvcLvl>")
            appendLine("        <LclInstrm><Cd>CORE</Cd></LclInstrm>")
            appendLine("        <SeqTp>RCUR</SeqTp>")
            appendLine("      </PmtTpInf>")

            appendLine("      <ReqdColltnDt>$collectionDateStr</ReqdColltnDt>")

            // Creditor
            appendLine("      <Cdtr>")
            appendLine("        <Nm>${escapeXml(clubState.creditorName)}</Nm>")
            appendLine("      </Cdtr>")

            // Creditor Account (IBAN)
            appendLine("      <CdtrAcct>")
            appendLine("        <Id><IBAN>${clubState.creditorIban.replace(" ", "")}</IBAN></Id>")
            appendLine("      </CdtrAcct>")

            // Creditor Agent (BIC)
            if (clubState.creditorBic.isNotBlank()) {
                appendLine("      <CdtrAgt>")
                appendLine("        <FinInstnId><BICFI>${clubState.creditorBic.replace(" ", "")}</BICFI></FinInstnId>")
                appendLine("      </CdtrAgt>")
            }

            appendLine("      <ChrgBr>SLEV</ChrgBr>")

            // Creditor Scheme ID
            appendLine("      <CdtrSchmeId>")
            appendLine("        <Id>")
            appendLine("          <PrvtId>")
            appendLine("            <Othr>")
            appendLine("              <Id>${clubState.creditorId.replace(" ", "")}</Id>")
            appendLine("              <SchmeNm><Prtry>SEPA</Prtry></SchmeNm>")
            appendLine("            </Othr>")
            appendLine("          </PrvtId>")
            appendLine("        </Id>")
            appendLine("      </CdtrSchmeId>")

            // --- INDIVIDUAL TRANSACTIONS ---
            for (tx in transactions) {
                appendLine("      <DrctDbtTxInf>")
                appendLine("        <PmtId>")
                appendLine("          <EndToEndId>${escapeXml(tx.endToEndId)}</EndToEndId>")
                appendLine("        </PmtId>")

                val formattedAmount = String.format(Locale.US, "%.2f", tx.amount)
                appendLine("""        <InstdAmt Ccy="EUR">$formattedAmount</InstdAmt>""")

                appendLine("        <DrctDbtTx>")
                appendLine("          <MndtRltdInf>")
                appendLine("            <MndtId>${escapeXml(tx.mandateId)}</MndtId>")
                appendLine("            <DtOfSgntr>${tx.mandateSignatureDate}</DtOfSgntr>")
                appendLine("            <AmdmntInd>false</AmdmntInd>")
                appendLine("          </MndtRltdInf>")
                appendLine("        </DrctDbtTx>")

                // Debtor Agent (BIC) - optional
                if (!tx.debtorBic.isNullOrBlank()) {
                    appendLine("        <DbtrAgt>")
                    appendLine("          <FinInstnId><BICFI>${tx.debtorBic.replace(" ", "")}</BICFI></FinInstnId>")
                    appendLine("        </DbtrAgt>")
                }

                // Debtor
                appendLine("        <Dbtr>")
                appendLine("          <Nm>${escapeXml(tx.debtorName)}</Nm>")
                appendLine("        </Dbtr>")

                // Debtor Account
                appendLine("        <DbtrAcct>")
                appendLine("          <Id><IBAN>${tx.debtorIban.replace(" ", "")}</IBAN></Id>")
                appendLine("        </DbtrAcct>")

                // Remittance Info
                appendLine("        <RmtInf>")
                appendLine("          <Ustrd>${escapeXml(tx.remittanceInfo)}</Ustrd>")
                appendLine("        </RmtInf>")

                appendLine("      </DrctDbtTxInf>")
            }

            appendLine("    </PmtInf>")
            appendLine("  </CstmrDrctDbtInitn>")
            appendLine("</Document>")
        }
    }

    /**
     * Escapes predefined XML entities in the given text string.
     *
     * @param input The unescaped string to process.
     * @return The sanitized string safe for inclusion in XML text nodes and attribute values.
     */
    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}