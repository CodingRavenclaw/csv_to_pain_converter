package com.github.codingravenclaw.csv_to_pain_converter.services

import java.math.BigInteger
import kotlin.text.iterator

object IbanService {

    /**
     * Validates a German IBAN using the standard ISO 13616 Modulo 97 checksum algorithm.
     *
     * @param iban The IBAN string to validate (can contain spaces or formatting characters).
     * @return `true` if the IBAN is valid according to length and Modulo 97 check; `false` otherwise.
     */
    fun isValidIban(iban: String): Boolean {
        val clean: String = iban.uppercase().replace(Regex("[^A-Z0-9]"), "")

        if (clean.length != 22) return false

        val rearranged: String = clean.substring(4) + clean.substring(0, 4)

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