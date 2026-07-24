package org.example.csv_to_pain_converter.util

import java.math.BigInteger

object IbanUtils {

    fun formatIban(input: String): String {
        val clean = input.uppercase().replace(Regex("[^A-Z0-9]"), "")
        return clean.chunked(4).joinToString(" ")
    }

    fun isValidIban(iban: String): Boolean {
        val clean = iban.uppercase().replace(Regex("[^A-Z0-9]"), "")

        if (clean.length != 22) return false

        val rearranged = clean.substring(4) + clean.substring(0, 4)

        val numericIban = StringBuilder()
        for (char in rearranged) {
            if (char.isDigit()) {
                numericIban.append(char)
            } else if (char in 'A'..'Z') {
                numericIban.append(char - 'A' + 10)
            } else {
                return false
            }
        }

        val total = BigInteger(numericIban.toString())
        return total.mod(BigInteger.valueOf(97)) == BigInteger.ONE
    }
}