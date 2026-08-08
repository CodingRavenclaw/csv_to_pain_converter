package com.github.codingravenclaw.csv_to_pain_converter.model

import java.math.BigDecimal

data class DirectDebitTransaction(
    val debtorName: String,
    val debtorIban: String,
    val debtorBic: String? = null,
    val amount: BigDecimal,
    val remittanceInfo: String,
    val mandateId: String,
    val mandateSignatureDate: String = "2026-01-01",
    val endToEndId: String = "NOTPROVIDED"
)
